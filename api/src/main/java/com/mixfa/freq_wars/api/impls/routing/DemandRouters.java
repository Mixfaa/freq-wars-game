package com.mixfa.freq_wars.api.impls.routing;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.network.DemandCalculator;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ConnectionSelectData;

import java.util.HashSet;

import static com.mixfa.freq_wars.api.enumeration.StructureType.MINER;
import static com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.PROCESSED;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;

/** Demand-driven built-in routers (single-hop on-demand, supply-with-core fallback, and multi-hop demand). */
public final class DemandRouters {
    private DemandRouters() {
    }

    public static class OnDemandRouter extends ResourceRouter {
        private int lastUsedPortIndex = -1;

        public OnDemandRouter(StructureControl ctrl) {
            super(ctrl);
        }

        private long demandOf(StructureControl ctrl, StructureControl source, StructureControl port, ResourceType type) {
            var visited = new HashSet<Integer>();
            visited.add(ctrl.id());
            if (source != null) visited.add(source.id());
            return DemandCalculator.requestedAmount(port, type, visited);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            var ports = ctrl.ports().outputs();
            int count = ports.size();
            if (count == 0) return SKIPPED;
            var type = token.resourceType();
            boolean tokenSent = false;
            int start = lastUsedPortIndex;
            for (int i = 1; i <= count; i++) {
                int index = (start + i) % count;
                var port = ports.get(index);
                if (!eligible(port, source, outputs)) continue;
                long needed = demandOf(ctrl, source, port, type);
                if (needed <= 0) continue;

                var shipment = sliceShipment(ctrl, token, tokenSent, needed);
                if (shipment == null) break;
                if (shipment == token) tokenSent = true;
                ctrl.queueSend(port, shipment, flags);
                lastUsedPortIndex = index;
            }
            return tokenSent ? PROCESSED : SKIPPED;
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            var ports = ctrl.ports().outputs();
            int count = ports.size();
            if (count == 0) return false;
            boolean sentAny = false;
            int start = lastUsedPortIndex;
            for (int i = 1; i <= count; i++) {
                int index = (start + i) % count;
                var port = ports.get(index);
                if (!eligible(port, ctrl, outputs)) continue;
                long needed = demandOf(ctrl, ctrl, port, type);
                if (needed <= 0) continue;
                long available = ctrl.resources().getOrDefault(type, 0L);
                long amount = Math.min(available, needed);
                if (amount <= 0) break;
                ctrl.queueSend(port, ctrl.obtainToken(type, amount), 0);
                lastUsedPortIndex = index;
                sentAny = true;
            }
            return sentAny;
        }
    }

    public static final class SupplyRouter extends OnDemandRouter {
        public SupplyRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            if (super.route(ctrl, source, token, flags, outputs) == PROCESSED) return PROCESSED;
            if (sendToCore(ctrl, source, token, flags, outputs) == PROCESSED) return PROCESSED;
            // Only producers choose an unsolicited relay, so automatic relays cannot bounce stock in a cycle.
            if (source == ctrl) {
                var relay = ctrl.ports().outputs().selectFirstOrNull(port -> eligible(port, source, outputs)
                    && DemandCalculator.isRelay(port));
                if (relay != null) {
                    mergeStored(ctrl, token);
                    ctrl.queueSend(relay, token, flags);
                    return PROCESSED;
                }
            }
            return SKIPPED;
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            boolean sentAny = super.flushStored(ctrl, type, stored, outputs);
            long remaining = ctrl.resources().getOrDefault(type, 0L);
            if (remaining <= 0) return sentAny;
            var core = ctrl.ports().outputs().selectFirstOrNull(port -> port.isCloudStorage() && eligible(port, ctrl, outputs));
            if (core != null) {
                ctrl.queueSend(core, ctrl.obtainToken(type, remaining), 0);
                return true;
            }
            if (ctrl.structureType() == MINER || ctrl.structureType() == PROCESSOR) {
                var relay = ctrl.ports().outputs().selectFirstOrNull(port -> eligible(port, ctrl, outputs) && DemandCalculator.isRelay(port));
                if (relay != null) {
                    ctrl.queueSend(relay, ctrl.obtainToken(type, remaining), 0);
                    return true;
                }
            }
            return sentAny;
        }
    }

    public static final class MultiHopDemandRouter extends ResourceRouter {
        private static final RoutingTargetSelector REQUESTING = RoutingTargetSelector.requesting();

        public MultiHopDemandRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            var game = GameCtx.instance();
            if (game == null || game.networkRouter() == null) return SKIPPED;
            var router = game.networkRouter();
            var type = token.resourceType();
            var excluded = new HashSet<Integer>();
            excluded.add(ctrl.id());
            if (source != null) excluded.add(source.id());
            var selector = RoutingTargetSelector.excluding(REQUESTING, excluded);
            boolean tokenSent = false;

            while (true) {
                var routedList = router.routeFirst(ctrl, token, selector);
                if (routedList.isEmpty()) break;

                var route = routedList.getFirst().routingData();
                int destId = route.destination();
                excluded.add(destId);

                var next = route.findNext(ctrl.id(), ctrl.ports()).orElse(null);
                if (next == null || !eligible(next, source, outputs)) continue;
                var dest = game.structure(destId);
                if (dest == null) continue;
                long needed = DemandCalculator.directRequestedAmount(dest, type);
                if (needed <= 0) continue;

                var shipment = sliceShipment(ctrl, token, tokenSent, needed);
                if (shipment == null) break;
                if (shipment == token) tokenSent = true;
                ctrl.queueSend(next, new RoutedResourceToken(route, shipment), flags);
            }
            return tokenSent ? PROCESSED : SKIPPED;
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            var token = ctrl.obtainToken(type, stored);
            var result = route(ctrl, ctrl, token, 0, outputs);
            if (result == PROCESSED) return true;
            boolean partiallySent = token.amount() < stored;
            ctrl.putTokenIfPossible(token);
            return partiallySent;
        }
    }
}
