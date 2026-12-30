package com.mixfa.freq_wars.api.impls.routing;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.BalancingData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ConnectionSelectData;

import static com.mixfa.freq_wars.api.network.PacketReceivedResult.PROCESSED;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;

/** Simple single-hop distribution routers (core-only, round-robin, equal split, and share-based). */
public final class SimpleRouters {
    private SimpleRouters() {
    }

    public static final class CloudStorageRouter extends ResourceRouter {
        public CloudStorageRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            return sendToCore(ctrl, source, token, flags, outputs);
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            var core = ctrl.ports().outputs().selectFirstOrNull(port -> port.isCloudStorage() && eligible(port, ctrl, outputs));
            if (core == null) return false;
            ctrl.queueSend(core, ctrl.obtainToken(type, stored), 0);
            return true;
        }
    }

    public static final class RoundRobinRouter extends ResourceRouter {
        private int lastUsedPortIndex = -1;
        // Retained for saves made with CircularRouterImpl. Read the current editor data on every delivery.
        @SuppressWarnings("unused")
        private ConnectionSelectData enabledOutputs;

        public RoundRobinRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            var ports = ctrl.ports().outputs();
            int count = ports.size();
            for (int i = 1; i <= count; i++) {
                int index = (lastUsedPortIndex + i) % count;
                var port = ports.get(index);
                if (!eligible(port, source, outputs)) continue;
                mergeStored(ctrl, token);
                ctrl.queueSend(port, token, flags);
                lastUsedPortIndex = index;
                return PROCESSED;
            }
            return SKIPPED;
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            var ports = ctrl.ports().outputs();
            int count = ports.size();
            for (int i = 1; i <= count; i++) {
                int index = (lastUsedPortIndex + i) % count;
                var port = ports.get(index);
                if (!eligible(port, ctrl, outputs)) continue;
                ctrl.queueSend(port, ctrl.obtainToken(type, stored), 0);
                lastUsedPortIndex = index;
                return true;
            }
            return false;
        }
    }

    public static final class EqualSplitRouter extends ResourceRouter {
        public EqualSplitRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            int remaining = 0;
            for (var port : ctrl.ports().outputs()) if (eligible(port, source, outputs)) remaining++;
            if (remaining == 0) return SKIPPED;
            mergeStored(ctrl, token);
            for (var port : ctrl.ports().outputs()) {
                if (!eligible(port, source, outputs)) continue;
                long amount = Math.ceilDiv(token.amount(), remaining--);
                if (amount == token.amount()) {
                    ctrl.queueSend(port, token, flags);
                    break;
                }
                ctrl.queueSend(port, token.take(amount), flags);
            }
            return PROCESSED;
        }

        @Override
        protected boolean flushStored(StructureControl ctrl, ResourceType type, long stored, ConnectionSelectData outputs) {
            int remaining = 0;
            for (var port : ctrl.ports().outputs()) if (eligible(port, ctrl, outputs)) remaining++;
            if (remaining == 0) return false;
            return route(ctrl, ctrl, ctrl.obtainToken(type, stored), 0, outputs) == PROCESSED;
        }
    }

    public static final class ShareRouter extends ResourceRouter {
        public ShareRouter(StructureControl ctrl) {
            super(ctrl);
            ctrl.findFirstDataOfClassOrPut(BalancingData.class, node -> new BalancingData("Port shares", node.id()));
        }

        @Override
        protected boolean flushesBuffer() {
            return false;
        }

        @Override
        protected PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                             long flags, ConnectionSelectData outputs) {
            var data = ctrl.findFirstDataOfClass(BalancingData.class);
            if (data == null) return SKIPPED;
            var shares = data.getTable().get(token.resourceType());
            if (shares == null) return SKIPPED;
            boolean hasTarget = false;
            for (var port : ctrl.ports().outputs()) {
                if (!eligible(port, source, outputs)) continue;
                float share = shares.getOrDefault(port.id(), 0f);
                if (share > 0 && share <= 1) {
                    hasTarget = true;
                    break;
                }
            }
            if (!hasTarget) return SKIPPED;
            mergeStored(ctrl, token);
            long total = token.amount();
            double cumulative = 0;
            for (var port : ctrl.ports().outputs()) {
                if (!eligible(port, source, outputs)) continue;
                float share = shares.getOrDefault(port.id(), 0f);
                if (!(share > 0 && share <= 1)) continue;
                cumulative = Math.min(1, cumulative + share);
                long amount = Math.round(total * cumulative) - (total - token.amount());
                if (amount <= 0) continue;
                if (amount >= token.amount()) {
                    ctrl.queueSend(port, token, flags);
                    return PROCESSED;
                }
                ctrl.queueSend(port, token.take(amount), flags);
            }
            if (token.amount() == total) return SKIPPED;
            ctrl.putToken(token);
            return PROCESSED;
        }
    }
}
