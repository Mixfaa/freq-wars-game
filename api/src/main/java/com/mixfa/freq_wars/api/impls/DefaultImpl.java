package com.mixfa.freq_wars.api.impls;

import com.mixfa.freq_wars.api.StructureCreators;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.impls.routing.CombatBehaviors.LocalStorage;
import com.mixfa.freq_wars.api.impls.routing.CombatBehaviors.NearestTargetJammer;
import com.mixfa.freq_wars.api.impls.routing.CombatBehaviors.RadarBroadcaster;
import com.mixfa.freq_wars.api.impls.routing.CombatBehaviors.Service;
import com.mixfa.freq_wars.api.impls.routing.DemandRouters.MultiHopDemandRouter;
import com.mixfa.freq_wars.api.impls.routing.DemandRouters.OnDemandRouter;
import com.mixfa.freq_wars.api.impls.routing.DemandRouters.SupplyRouter;
import com.mixfa.freq_wars.api.impls.routing.ResourceRouter;
import com.mixfa.freq_wars.api.impls.routing.SimpleRouters.CloudStorageRouter;
import com.mixfa.freq_wars.api.impls.routing.SimpleRouters.EqualSplitRouter;
import com.mixfa.freq_wars.api.impls.routing.SimpleRouters.RoundRobinRouter;
import com.mixfa.freq_wars.api.impls.routing.SimpleRouters.ShareRouter;
import com.mixfa.freq_wars.api.impls.routing.UseRouter;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.network.DemandCalculator;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.BooleanData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ChannelData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.RoutingData;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.function.Function;

import static com.mixfa.freq_wars.api.enumeration.StructureType.*;

public final class DefaultImpl {
    private DefaultImpl() {
    }

    public static final String RECIPE_INPUTS = "processor.inputs";
    public static final String CORE_REFILL = "supply.core";
    public static final String STOCK_LIMIT = DemandCalculator.STOCK_LIMIT;
    public static final String BATCH = "routing.batch";
    public static final String CHANNEL_BUS = "routing.channel";
    private static final String ROUTING_SETTINGS_IMPLEMENTATION = "UseRouter (node routing settings)";
    private static final String PUB_SUB_BUS_IMPLEMENTATION = "Pub-Sub bus (UseRouter)";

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

        registerRoutingPrimitives(game);

        game.registerCreator(ROUTING_SETTINGS_IMPLEMENTATION, ctrl -> attach(ctrl, UseRouter.create(ctrl)));
        game.registerPacketHandler(ROUTING_SETTINGS_IMPLEMENTATION, UseRouter::create);
        game.registerCreator(PUB_SUB_BUS_IMPLEMENTATION, ctrl -> attach(ctrl, UseRouter.createPubSub(ctrl)));
        game.registerPacketHandler(PUB_SUB_BUS_IMPLEMENTATION, UseRouter::createPubSub);

        registerRoute(game, "Round robin", RoundRobinRouter::new);
        registerRoute(game, "Split equally", EqualSplitRouter::new);
        registerRoute(game, "Split by resource and port share", ShareRouter::new);
        registerRoute(game, "Send only to requesting ports", OnDemandRouter::new);
        registerRoute(game, "Route to requesting nodes (multi-hop)", MultiHopDemandRouter::new);
        registerRoute(game, "Send to connected core", CloudStorageRouter::new);
        for (var type : ROUTING_TYPES)
            game.registerCreator(type, "Store locally", _ -> new LocalStorage());
    }

    private static void registerRoutingPrimitives(Game game) {
        game.registerPacketRoutingPredicate("All packets", _ -> PacketRoutingPredicate.allPackets());
        game.registerPacketRoutingPredicate("Non-resource packets", _ -> PacketRoutingPredicate.nonResourcePackets());
        game.registerPacketRoutingPredicate("Not locally requested", _ -> PacketRoutingPredicate.notLocallyRequested());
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
        game.registerRoutingTargetSelector("Requesting targets", _ -> RoutingTargetSelector.requesting());
        game.registerRoutingTargetSelector("Matching channel (Pub-Sub)", ctrl -> {
            ctrl.findFirstDataOfClassOrPut(ChannelData.class, CHANNEL_BUS,
                _ -> new ChannelData("Pub-Sub channels", CHANNEL_BUS));
            return RoutingTargetSelector.matchingChannel();
        });
        game.registerRoutingTargetSelector("By channel", _ -> RoutingTargetSelector.byChannel());
        game.registerRoutingTargetSelector("Fair demand (rate & recency)", ctrl -> {
            var routingData = ctrl.findFirstDataOfClass(RoutingData.class);
            if (routingData != null && routingData.getRoutingSettings().observers().stream()
                    .noneMatch(RoutingObserver.RecordDispatch.class::isInstance)) {
                routingData.getRoutingSettings().observers().add(RoutingObserver.recordDispatch());
            }
            return RoutingTargetSelector.fairDemand();
        });
        for (var type : StructureType.values()) {
            game.registerRoutingTargetSelector("Targets: " + Utils.formatEnumName(type),
                _ -> RoutingTargetSelector.byStructureType(type));
        }

        game.registerRoutingObserver("Record dispatch history", _ -> RoutingObserver.recordDispatch());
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

    public static String displayName(Object implementation) {
        return switch (implementation) {
            case null -> "Local storage";
            case LocalStorage _ -> "Local storage";
            case Service service -> service == Service.REPAIR ? "Repair nearby structures" : "Damage nearby enemies";
            case SupplyRouter _ -> "Supply requested resources, then core";
            case OnDemandRouter _ -> "Send only to requesting ports";
            case MultiHopDemandRouter _ -> "Route to requesting nodes (multi-hop)";
            case CloudStorageRouter _ -> "Send to connected core";
            case RoundRobinRouter _ -> "Round robin";
            case EqualSplitRouter _ -> "Split equally";
            case ShareRouter _ -> "Split by resource and port share";
            case RadarBroadcaster _ -> "Broadcast targets to jammers";
            case NearestTargetJammer _ -> "Track nearest radar target";
            default -> implementation.getClass().getSimpleName();
        };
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

    /** Amount of {@code type} that {@code port} directly requests via its own ResourceData and stock threshold. */
    public static long directRequestedAmount(StructureControl port, ResourceType type) {
        return DemandCalculator.directRequestedAmount(port, type);
    }

    /** Amount of {@code type} requested directly by {@code port} or transitively through downstream relays. */
    public static long requestedAmount(StructureControl port, ResourceType type) {
        return DemandCalculator.requestedAmount(port, type);
    }
}
