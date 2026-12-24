package com.mixfa.freq_wars.api.impls;

import com.mixfa.freq_wars.api.StructureCreators;
import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.RoutingSettings;
import com.mixfa.freq_wars.api.network.RoutingPredicate;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.*;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.function.Function;

import static com.mixfa.freq_wars.api.enumeration.StructureType.*;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.*;

public final class DefaultImpl {
    private DefaultImpl() {}

    public static final String RECIPE_INPUTS = "processor.inputs";
    public static final String CORE_REFILL = "supply.core";
    public static final String STOCK_LIMIT = "supply.target";
    public static final String BATCH = "routing.batch";

    public static void registerDefaults(Game game) {
        game.registerCreator(MINER, "Mine and distribute", ctrl -> attach(ctrl, new SupplyRouter(ctrl)));
        game.registerCreator(PROCESSOR, "Store inputs and distribute products", ctrl -> attach(ctrl, new SupplyRouter(ctrl)));
        game.registerCreator(DATABASE, "Supply requested resources, then core", ctrl -> attach(ctrl, new SupplyRouter(ctrl)));
        game.registerCreator(TRANSMITTER, "Relay supplies to consumers and core", ctrl -> attach(ctrl, new SupplyRouter(ctrl)));
        game.registerCreator(HEALER, "Repair nearby structures", _ -> Service.REPAIR);
        game.registerCreator(PORTABLE_JAMMER, "Damage nearby enemies", _ -> Service.AREA_DAMAGE);
        game.registerCreator(RADAR, "Broadcast targets to jammers", ctrl -> attach(ctrl, new RadarBroadcaster(ctrl)));
        game.registerCreator("Track nearest radar target", (StructureCreators.Jammer<?>) (ctrl, unit) ->
                attach(ctrl, new NearestTargetJammer(unit)));

        for (var selector : Selector.values())
            game.registerRoutingPredicate(selector.label, selector);

        game.registerPacketHandler("Supply requested resources, then core", SupplyRouter::new);
        game.registerPacketHandler("Broadcast targets to jammers", RadarBroadcaster::new);
        registerRoute(game, "Round robin", RoundRobinRouter::new);
        registerRoute(game, "Split equally", EqualSplitRouter::new);
        registerRoute(game, "Split by resource and port share", ShareRouter::new);
        registerRoute(game, "Send only to requesting ports", OnDemandRouter::new);
        registerRoute(game, "Send to connected core", CloudStorageRouter::new);
        for (var type : new StructureType[]{MINER, PROCESSOR, DATABASE, TRANSMITTER})
            game.registerCreator(type, "Store locally", _ -> new LocalStorage());
    }

    public static void init() {
        registerDefaults(GameCtx.instance());
    }

    private static void registerRoute(Game game, String name, Function<StructureControl, ResourceRouter> factory) {
        for (var type : new StructureType[]{MINER, PROCESSOR, DATABASE, TRANSMITTER})
            game.registerCreator(type, name, ctrl -> attach(ctrl, factory.apply(ctrl)));
        game.registerPacketHandler(name, factory::apply);
    }

    public static Structure outpost(StructureControl ctrl) {
        return attach(ctrl, new SupplyRouter(ctrl));
    }

    private static Structure attach(StructureControl ctrl, Behavior behavior) {
        ctrl.addPacketHandler(behavior);
        return behavior;
    }

    public static String displayName(Object implementation) {
        if (implementation == null) return "Local storage";
        if (implementation instanceof Service service) return service == Service.REPAIR
                ? "Repair nearby structures" : "Damage nearby enemies";
        return implementation instanceof Behavior || implementation instanceof LocalStorage
                ? implementation.toString() : implementation.getClass().getSimpleName();
    }

    // These services run in the health and damage systems and only need an inventory.
    private enum Service implements Structure { REPAIR, AREA_DAMAGE }

    private interface Behavior extends Structure, PacketHandler {}

    public static boolean storesLocally(Structure implementation) {
        return implementation instanceof LocalStorage;
    }

    private static final class LocalStorage implements Structure {
        @Override public String toString() { return "Local storage"; }
    }

    private static ConnectionSelectData outputs(StructureControl ctrl) {
        return ctrl.findFirstDataOfClassOrPut(ConnectionSelectData.class,
                _ -> new ConnectionSelectData("Output ports"));
    }

    public static void addSupplySettings(StructureControl ctrl) {
        ctrl.findFirstDataOfClassOrPut(BooleanData.class, CORE_REFILL,
                _ -> new BooleanData("Refill requests from connected core", CORE_REFILL));
        ctrl.findFirstDataOfClassOrPut(NumberData.class, STOCK_LIMIT, _ -> {
            NumberData target = new NumberData("Request threshold per resource", STOCK_LIMIT);
            target.setValue(100);
            return target;
        });
    }

    /** Return one restock shipment per available core transmission. Zero never drains unlimited stock. */
    public static final class CoreSupplier {
        private int nextPort;

        public void supply(StructureControl core) {
            var ports = core.ports();
            for (int i = 0; i < ports.size(); i++) {
                var port = ports.get(nextPort % ports.size());
                nextPort = (nextPort + 1) % ports.size();
                var refill = port.findFirstDataOfClass(BooleanData.class, CORE_REFILL);
                if (refill == null || !refill.isValue() || !port.isEnabled() || !port.isHealthy()) continue;
                var limit = port.findFirstDataOfClass(NumberData.class, STOCK_LIMIT);
                if (limit == null) continue;
                long target = limit.getValue().longValue();
                if (target <= 0) continue;
                long free = port.unreservedSpace();
                if (free <= 0) continue;
                for (var data : port.data()) {
                    if (!(data instanceof ResourceData request)) continue;
                    for (var type : request.getResourceTypes()) {
                        long needed = target - port.resources().getOrDefault(type, 0L)
                                - port.incomingResources().getOrDefault(type, 0L);
                        long amount = Math.min(free, Math.min(needed, core.resources().getOrDefault(type, 0L)));
                        if (amount <= 0) continue;
                        core.send(port, core.obtainToken(type, amount), 0);
                        return;
                    }
                }
            }
        }
    }

    public enum Selector implements RoutingPredicate {
        RESOURCE_DEMAND(RoutingSettings.RESOURCE_DEMAND, DefaultImpl::requestedPacket),
        STORAGE(RoutingSettings.STORAGE, (target, packet) ->
                target.structureType() == DATABASE && target.isLocalStorage() && fits(target, packet)),
        CORE(RoutingSettings.CORE, (target, packet) -> target.isCloudStorage() && fits(target, packet));

        private final String label;
        private final RoutingPredicate predicate;

        Selector(String label, RoutingPredicate predicate) {
            this.label = label;
            this.predicate = predicate;
        }

        @Override
        public boolean test(StructureControl target, NetworkPacket packet) {
            return predicate.test(target, packet);
        }

        private static boolean fits(StructureControl target, NetworkPacket packet) {
            return packet instanceof ResourceToken token && target.unreservedSpace() >= token.amount();
        }
    }

    public static boolean requestedPacket(StructureControl target, NetworkPacket packet) {
        return packet instanceof ResourceToken token && requests(target, token.resourceType(), token.amount());
    }

    private static boolean requests(StructureControl port, ResourceType type, long amount) {
        if (port.unreservedSpace() < amount) return false;
        var requested = port.findFirstDataOfClass(ResourceData.class, data -> data.getResourceTypes().contains(type));
        if (requested == null) return false;
        var limit = port.findFirstDataOfClass(NumberData.class, STOCK_LIMIT);
        return limit == null || limit.getValue().longValue() <= 0
                || limit.getValue().longValue() - port.resources().getOrDefault(type, 0L)
                    - port.incomingResources().getOrDefault(type, 0L) >= amount;
    }

    private abstract static class ResourceRouter implements Behavior {
        ResourceRouter(StructureControl ctrl) {
            outputs(ctrl);
            ctrl.findFirstDataOfClassOrPut(NumberData.class, BATCH,
                    _ -> new NumberData("Minimum shipment (0 = send immediately)", BATCH));
        }

        @Override
        public final PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet,
                                                           StructureControl source, long flags) {
            if (!(packet instanceof ResourceToken token) || !ctrl.isEnabled() || !ctrl.isHealthy()) return SKIPPED;
            // Producers receive their own production from the simulation. Keep delivered supplies local.
            if (source != ctrl && (ctrl.structureType() == PROCESSOR || ctrl.structureType() == MINER))
                return SKIPPED;
            var type = token.resourceType();
            long stored = ctrl.resources().getOrDefault(type, 0L);
            var batch = ctrl.findFirstDataOfClass(NumberData.class, BATCH);
            if (batch != null && stored + token.amount() < batch.getValue().longValue()) return SKIPPED;
            if (stored > 0) token.put(ctrl.obtainToken(type, stored));
            var selected = ctrl.findFirstDataOfClassOr(ConnectionSelectData.class, ConnectionSelectData.AllEnabled.instance);
            return route(ctrl, source, token, flags, selected);
        }

        abstract PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                            long flags, ConnectionSelectData outputs);

        static boolean eligible(StructureControl port, StructureControl source, ConnectionSelectData outputs) {
            return port != source && outputs.isEnabled(port) && port.isEnabled() && port.isHealthy();
        }

        static int next(StructureControl ctrl, StructureControl source, ResourceToken token, long flags,
                        ConnectionSelectData outputs, int last, boolean demandOnly) {
            var ports = ctrl.ports();
            for (int i = 1; i <= ports.size(); i++) {
                int index = (last + i) % ports.size();
                var port = ports.get(index);
                if (!eligible(port, source, outputs)) continue;
                if (demandOnly && !requests(port, token.resourceType(), 1)) continue;
                ctrl.send(port, token, flags);
                return index;
            }
            return -1;
        }
    }

    private static class OnDemandRouter extends ResourceRouter {
        private int lastUsedPortIndex = -1;
        OnDemandRouter(StructureControl ctrl) { super(ctrl); }
        @Override public String toString() { return "Send only to requesting ports"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            int index = next(ctrl, source, token, flags, outputs, lastUsedPortIndex, true);
            if (index < 0) return SKIPPED;
            lastUsedPortIndex = index;
            return PROCESSED;
        }
    }

    private static final class SupplyRouter extends OnDemandRouter {
        SupplyRouter(StructureControl ctrl) { super(ctrl); }
        @Override public String toString() { return "Supply requested resources, then core"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            if (super.route(ctrl, source, token, flags, outputs) == PROCESSED) return PROCESSED;
            // Only producers choose an unsolicited relay, so automatic relays cannot bounce stock in a cycle.
            if (source == ctrl) {
                var relay = ctrl.ports().selectFirstOrNull(port -> eligible(port, source, outputs)
                        && (port.structureType() == DATABASE || port.structureType() == TRANSMITTER
                            || port.structureType() == OUTPOST));
                if (relay != null) {
                    ctrl.send(relay, token, flags);
                    return PROCESSED;
                }
            }
            return sendToCore(ctrl, source, token, flags, outputs);
        }
    }

    private static PacketReceivedResult sendToCore(StructureControl ctrl, StructureControl source, ResourceToken token,
                                                   long flags, ConnectionSelectData outputs) {
        var core = ctrl.ports().selectFirstOrNull(port -> port.isCloudStorage() && ResourceRouter.eligible(port, source, outputs));
        if (core == null) return SKIPPED;
        ctrl.send(core, token, flags);
        return PROCESSED;
    }

    private static final class CloudStorageRouter extends ResourceRouter {
        CloudStorageRouter(StructureControl ctrl) { super(ctrl); }
        @Override public String toString() { return "Send to connected core"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            return sendToCore(ctrl, source, token, flags, outputs);
        }
    }

    private static final class RoundRobinRouter extends ResourceRouter {
        private int lastUsedPortIndex = -1;
        // Retained for saves made with CircularRouterImpl. Read the current editor data on every delivery.
        private ConnectionSelectData enabledOutputs;
        RoundRobinRouter(StructureControl ctrl) { super(ctrl); }
        @Override public String toString() { return "Round robin"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            int index = next(ctrl, source, token, flags, outputs, lastUsedPortIndex, false);
            if (index < 0) return SKIPPED;
            lastUsedPortIndex = index;
            return PROCESSED;
        }
    }

    private static final class EqualSplitRouter extends ResourceRouter {
        EqualSplitRouter(StructureControl ctrl) { super(ctrl); }
        @Override public String toString() { return "Split equally"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            int remaining = 0;
            for (var port : ctrl.ports()) if (eligible(port, source, outputs)) remaining++;
            if (remaining == 0) return SKIPPED;
            for (var port : ctrl.ports()) {
                if (!eligible(port, source, outputs)) continue;
                long amount = Math.ceilDiv(token.amount(), remaining--);
                if (amount == token.amount()) {
                    ctrl.send(port, token, flags);
                    break;
                }
                ctrl.send(port, token.take(amount), flags);
            }
            return PROCESSED;
        }
    }

    private static final class ShareRouter extends ResourceRouter {
        ShareRouter(StructureControl ctrl) {
            super(ctrl);
            ctrl.findFirstDataOfClassOrPut(BalancingData.class, node -> new BalancingData("Port shares", node.id()));
        }
        @Override public String toString() { return "Split by resource and port share"; }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            var data = ctrl.findFirstDataOfClass(BalancingData.class);
            if (data == null) return SKIPPED;
            var shares = data.getTable().get(token.resourceType());
            if (shares == null) return SKIPPED;
            long total = token.amount();
            double cumulative = 0;
            for (var port : ctrl.ports()) {
                if (!eligible(port, source, outputs)) continue;
                float share = shares.getOrDefault(port.id(), 0f);
                if (!(share > 0 && share <= 1)) continue;
                cumulative = Math.min(1, cumulative + share);
                long amount = Math.round(total * cumulative) - (total - token.amount());
                if (amount <= 0) continue;
                if (amount >= token.amount()) {
                    ctrl.send(port, token, flags);
                    return PROCESSED;
                }
                ctrl.send(port, token.take(amount), flags);
            }
            if (token.amount() == total) return SKIPPED;
            ctrl.putToken(token);
            return PROCESSED;
        }
    }

    private static final class RadarBroadcaster implements Behavior {
        RadarBroadcaster(StructureControl ctrl) { outputs(ctrl); }
        @Override public String toString() { return "Broadcast targets to jammers"; }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent) || !ctrl.isEnabled()) return SKIPPED;
            var selected = outputs(ctrl);
            for (var port : ctrl.ports())
                if (port.structureType() == JAMMER && ResourceRouter.eligible(port, source, selected))
                    ctrl.send(port, packet, flags);
            return PROCESSED;
        }
    }

    private static final class NearestTargetJammer implements Behavior {
        private final JammerControlUnit jcu;
        NearestTargetJammer(JammerControlUnit jcu) { this.jcu = jcu; }
        @Override public String toString() { return "Track nearest radar target"; }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent.TargetsEvent event) || !jcu.isEnabled()) return SKIPPED;
            float x = ctrl.x() * GameConstants.TILE_WIDTH + GameConstants.TILE_WIDTH_HALF;
            float y = ctrl.y() * GameConstants.TILE_HEIGHT + GameConstants.TILE_HEIGHT_HALF;
            RadarTarget nearest = null;
            float best = Float.MAX_VALUE;
            for (var target : event.targets) {
                float distance = Utils.distanceSq(x, y, target.posX(), target.posY());
                if (distance < best) {
                    best = distance;
                    nearest = target;
                }
            }
            if (nearest != null) jcu.targetTo(nearest.posX(), nearest.posY());
            return PROCESSED;
        }
    }
}
