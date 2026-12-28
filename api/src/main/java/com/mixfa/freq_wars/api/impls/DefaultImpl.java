package com.mixfa.freq_wars.api.impls;

import com.mixfa.freq_wars.api.StructureCreators;
import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.core.*;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.*;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.List;
import java.util.function.Function;

import static com.mixfa.freq_wars.api.enumeration.StructureType.*;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.*;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    public static final String RECIPE_INPUTS = "processor.inputs";
    public static final String CORE_REFILL = "supply.core";
    public static final String STOCK_LIMIT = "supply.target";
    public static final String BATCH = "routing.batch";
    private static final String ROUTING_SETTINGS_IMPLEMENTATION = "UseRouter (node routing settings)";

    private static final StructureType[] ROUTING_TYPES = {MINER, PROCESSOR, DATABASE, TRANSMITTER};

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

        game.registerPacketHandler("Supply requested resources, then core", SupplyRouter::new);
        game.registerPacketHandler("Broadcast targets to jammers", RadarBroadcaster::new);

        game.registerPacketRoutingPredicate("All packets", _ -> PacketRoutingPredicate.allPackets());
        game.registerPacketRoutingPredicate("Non-resource packets", _ -> PacketRoutingPredicate.nonResourcePackets());
        for (var type : ResourceType.values()) {
            game.registerPacketRoutingPredicate("By resource: " + Utils.formatEnumName(type),
                _ -> PacketRoutingPredicate.byResourceType(type));
        }
        game.registerPacketRoutingPredicate("By type: resource token", _ -> PacketRoutingPredicate.byType(ResourceToken.class));
        game.registerPacketRoutingPredicate("By type: radar event", _ -> PacketRoutingPredicate.byType(RadarEvent.class));
        game.registerPacketRoutingPredicate("By type: routed packet", _ -> PacketRoutingPredicate.byType(RoutedNetworkPacket.class));

        game.registerRoutingTargetSelector("Any target", _ -> RoutingTargetSelector.anyTarget());
        game.registerRoutingTargetSelector("From list", _ -> RoutingTargetSelector.fromList());
        game.registerRoutingTargetSelector("Healthy targets", _ -> RoutingTargetSelector.healthy());
        game.registerRoutingTargetSelector("Enabled targets", _ -> RoutingTargetSelector.enabled());
        game.registerRoutingTargetSelector("Cloud storage targets", _ -> RoutingTargetSelector.cloudStorage());
        for (var type : StructureType.values()) {
            game.registerRoutingTargetSelector("Targets: " + Utils.formatEnumName(type),
                _ -> RoutingTargetSelector.byStructureType(type));
        }

        for (var type : ROUTING_TYPES)
            game.registerCreator(type, ROUTING_SETTINGS_IMPLEMENTATION,
                    ctrl -> attach(ctrl, createUseRouter(ctrl)));
        game.registerPacketHandler(ROUTING_SETTINGS_IMPLEMENTATION, DefaultImpl::createUseRouter);
        registerRoute(game, "Round robin", RoundRobinRouter::new);
        registerRoute(game, "Split equally", EqualSplitRouter::new);
        registerRoute(game, "Split by resource and port share", ShareRouter::new);
        registerRoute(game, "Send only to requesting ports", OnDemandRouter::new);
        registerRoute(game, "Send to connected core", CloudStorageRouter::new);
        for (var type : ROUTING_TYPES)
            game.registerCreator(type, "Store locally", _ -> new LocalStorage());
    }

    public static void init() {
        registerDefaults(GameCtx.instance());
    }

    private static void registerRoute(Game game, String name, Function<StructureControl, ResourceRouter> factory) {
        for (var type : ROUTING_TYPES)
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

    private static UseRouter createUseRouter(StructureControl ctrl) {
        if (ctrl.findFirstDataOfClass(RoutingData.class) == null)
            ctrl.data().add(new RoutingData("Packet routing", "routing.settings"));
        return new UseRouter(ctrl);
    }

    public static String displayName(Object implementation) {
        return switch (implementation) {
            case null -> "Local storage";
            case LocalStorage ignored -> "Local storage";
            case Service service -> service == Service.REPAIR ? "Repair nearby structures" : "Damage nearby enemies";
            case SupplyRouter ignored -> "Supply requested resources, then core";
            case OnDemandRouter ignored -> "Send only to requesting ports";
            case CloudStorageRouter ignored -> "Send to connected core";
            case RoundRobinRouter ignored -> "Round robin";
            case EqualSplitRouter ignored -> "Split equally";
            case ShareRouter ignored -> "Split by resource and port share";
            case RadarBroadcaster ignored -> "Broadcast targets to jammers";
            case NearestTargetJammer ignored -> "Track nearest radar target";
            default -> implementation.getClass().getSimpleName();
        };
    }

    // These services run in the health and damage systems and only need an inventory.
    private enum Service implements Structure {REPAIR, AREA_DAMAGE}


    private static final class LocalStorage implements Structure {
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

    private static boolean requests(StructureControl port, ResourceType type) {
        if (port.freeInventorySpace() <= 0) return false;
        var requested = port.findFirstDataOfClass(ResourceData.class, data -> data.getResourceTypes().contains(type));
        if (requested == null) return false;
        var limit = port.findFirstDataOfClass(NumberData.class, STOCK_LIMIT);
        return limit == null || limit.getValue().longValue() <= 0
            || port.resources().getOrDefault(type, 0L) < limit.getValue().longValue();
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
            var ports = ctrl.ports().outputs();
            for (int i = 1; i <= ports.size(); i++) {
                int index = (last + i) % ports.size();
                var port = ports.get(index);
                if (!eligible(port, source, outputs)) continue;
                if (demandOnly && !requests(port, token.resourceType())) continue;
                ctrl.queueSend(port, token, flags);
                return index;
            }
            return -1;
        }
    }

    private static class OnDemandRouter extends ResourceRouter {
        private int lastUsedPortIndex = -1;

        OnDemandRouter(StructureControl ctrl) {
            super(ctrl);
        }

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
        SupplyRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            if (super.route(ctrl, source, token, flags, outputs) == PROCESSED) return PROCESSED;
            // Only producers choose an unsolicited relay, so automatic relays cannot bounce stock in a cycle.
            if (source == ctrl) {
                var relay = ctrl.ports().outputs().selectFirstOrNull(port -> eligible(port, source, outputs)
                    && (port.structureType() == DATABASE || port.structureType() == TRANSMITTER
                    || port.structureType() == OUTPOST));
                if (relay != null) {
                    ctrl.queueSend(relay, token, flags);
                    return PROCESSED;
                }
            }
            return sendToCore(ctrl, source, token, flags, outputs);
        }
    }

    private static PacketReceivedResult sendToCore(StructureControl ctrl, StructureControl source, ResourceToken token,
                                                   long flags, ConnectionSelectData outputs) {
        var core = ctrl.ports().outputs().selectFirstOrNull(port -> port.isCloudStorage() && ResourceRouter.eligible(port, source, outputs));
        if (core == null) return SKIPPED;
        ctrl.queueSend(core, token, flags);
        return PROCESSED;
    }

    private static final class CloudStorageRouter extends ResourceRouter {
        CloudStorageRouter(StructureControl ctrl) {
            super(ctrl);
        }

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

        RoundRobinRouter(StructureControl ctrl) {
            super(ctrl);
        }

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
        EqualSplitRouter(StructureControl ctrl) {
            super(ctrl);
        }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            int remaining = 0;
            for (var port : ctrl.ports().outputs()) if (eligible(port, source, outputs)) remaining++;
            if (remaining == 0) return SKIPPED;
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
    }

    private static final class ShareRouter extends ResourceRouter {
        ShareRouter(StructureControl ctrl) {
            super(ctrl);
            ctrl.findFirstDataOfClassOrPut(BalancingData.class, node -> new BalancingData("Port shares", node.id()));
        }

        @Override
        PacketReceivedResult route(StructureControl ctrl, StructureControl source, ResourceToken token,
                                   long flags, ConnectionSelectData outputs) {
            var data = ctrl.findFirstDataOfClass(BalancingData.class);
            if (data == null) return SKIPPED;
            var shares = data.getTable().get(token.resourceType());
            if (shares == null) return SKIPPED;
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

    private static final class RadarBroadcaster implements Behavior {
        RadarBroadcaster(StructureControl ctrl) {
            outputs(ctrl);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl ctrl, NetworkPacket packet, StructureControl source, long flags) {
            if (!(packet instanceof RadarEvent) || !ctrl.isEnabled()) return SKIPPED;
            var selected = outputs(ctrl);
            for (var port : ctrl.ports().outputs())
                if (port.structureType() == JAMMER && ResourceRouter.eligible(port, source, selected))
                    ctrl.queueSend(port, packet, flags);
            return PROCESSED;
        }
    }

    private static final class NearestTargetJammer implements Behavior {
        private final JammerControlUnit jcu;

        NearestTargetJammer(JammerControlUnit jcu) {
            this.jcu = jcu;
        }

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

    private static final class UseRouter implements Behavior {
        private final StructureControl ctrl;

        public UseRouter(StructureControl ctrl) {
            this.ctrl = ctrl;
            ctrl.findFirstDataOfClassOrPut(NetworkStructData.RoutingData.class, node -> new RoutingData("Routing data", "routing-data-tag"));
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            var routingData = ctrl.findFirstDataOfClass(NetworkStructData.RoutingData.class);
            if (routingData == null) return SKIPPED;

            var gameCtx = GameCtx.instance();
            var router = gameCtx.networkRouter();
            var routingSettings = routingData.getRoutingSettings();
            var routingType = routingSettings.routingTypeFor(packet, structureControl);
            if (routingType == RoutingType.ROUTE) {
                var selector = routingSettings.targetsMustMatchFully() ?
                    RoutingTargetSelector.all(routingSettings.targetSelectors()) :
                    RoutingTargetSelector.any(routingSettings.targetSelectors());

                List<RoutedNetworkPacket<NetworkPacket>> routedPackets = packet instanceof ResourceToken
                    ? router.routeFirst(
                        structureControl,
                        packet,
                        selector
                    )
                    : router.routeAll(
                        structureControl,
                        packet,
                        selector
                    );

                if (routedPackets.isEmpty()) return SKIPPED;

                for (var routedPacket : routedPackets) {
                    var next = routedPacket.routingData().findNext(structureControl.id(), structureControl.ports()).orElse(null);
                    if (next == null) {
                        continue;
                    }
                    structureControl.queueSend(next, routedPacket, flags);
                }

                return PROCESSED;
            }

            return SKIPPED;
        }
    }
}
