package com.mixfa.freq_wars.api.impls.routing;

import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.network.DemandCalculator;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetScorer;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ChannelData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.RoutingData;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.HashSet;
import java.util.List;

import static com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.PROCESSED;
import static com.mixfa.freq_wars.api.network.PacketReceivedResult.SKIPPED;

/** Routes packets using per-node {@link RoutingData} predicates, target selectors, scorers, and observers. */
public final class UseRouter implements Behavior {
    // Retained for save compatibility with FieldSerializer; onPacketReceived uses its structureControl parameter.
    @SuppressWarnings("unused")
    private final StructureControl ctrl;

    public UseRouter(StructureControl ctrl) {
        this.ctrl = ctrl;
        ctrl.findFirstDataOfClassOrPut(RoutingData.class, _ -> new RoutingData("Routing data", "routing-data-tag"));
    }

    public static UseRouter create(StructureControl ctrl) {
        if (ctrl.findFirstDataOfClass(RoutingData.class) == null)
            ctrl.data().add(new RoutingData("Packet routing", "routing.settings"));
        return new UseRouter(ctrl);
    }

    public static UseRouter createPubSub(StructureControl ctrl) {
        ctrl.findFirstDataOfClassOrPut(ChannelData.class, DefaultImpl.CHANNEL_BUS,
            _ -> new ChannelData("Pub-Sub channels", DefaultImpl.CHANNEL_BUS));
        var routingData = ctrl.findFirstDataOfClassOrPut(RoutingData.class,
            _ -> new RoutingData("Packet routing", "routing.settings"));
        var settings = routingData.getRoutingSettings();
        if (settings.predicates().isEmpty()) {
            settings.predicates().add(PacketRoutingPredicate.notLocallyRequested());
        }
        if (settings.targetSelectors().isEmpty()) {
            settings.targetSelectors().add(RoutingTargetSelector.matchingChannel());
            settings.targetSelectors().add(RoutingTargetSelector.fairDemand());
            settings.targetsMustMatchFully(true);
        }
        if (settings.observers().isEmpty()) {
            settings.observers().add(RoutingObserver.recordDispatch());
        }
        return new UseRouter(ctrl);
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet,
                                                 StructureControl source, long flags) {
        if (!structureControl.isEnabled() || !structureControl.isHealthy()) return SKIPPED;
        var routingData = structureControl.findFirstDataOfClass(RoutingData.class);
        if (routingData == null) return SKIPPED;

        var gameCtx = GameCtx.instance();
        if (gameCtx == null || gameCtx.networkRouter() == null) return SKIPPED;
        var router = gameCtx.networkRouter();
        var routingSettings = routingData.getRoutingSettings();
        if (routingSettings.targetSelectors().isEmpty()) return SKIPPED;

        packet = Utils.unwrapPacket(packet);
        if (routingSettings.routingTypeFor(packet, structureControl) != RoutingType.ROUTE) return SKIPPED;

        var selector = routingSettings.targetsMustMatchFully()
            ? RoutingTargetSelector.all(routingSettings.targetSelectors())
            : RoutingTargetSelector.any(routingSettings.targetSelectors());

        if (packet instanceof ResourceToken token) {
            return routeResourceToken(structureControl, source, token, flags, gameCtx, routingSettings, selector);
        }

        List<RoutedNetworkPacket<NetworkPacket>> routedPackets = router.routeAll(
            structureControl, packet, selector, RoutingTargetScorer.fromSelector(selector));
        if (routedPackets.isEmpty()) return SKIPPED;

        for (var routedPacket : routedPackets) {
            var route = routedPacket.routingData();
            var next = route.findNext(structureControl.id(), structureControl.ports()).orElse(null);
            if (next == null) continue;
            var dest = gameCtx.structure(route.destination());
            if (dest != null) routingSettings.notifyRouted(structureControl, dest, packet);
            structureControl.queueSend(next, routedPacket, flags);
        }
        return PROCESSED;
    }

    private static PacketReceivedResult routeResourceToken(
            StructureControl structureControl,
            StructureControl source,
            ResourceToken token,
            long flags,
            com.mixfa.freq_wars.api.core.Game gameCtx,
            com.mixfa.freq_wars.api.nsdata.RoutingSettings routingSettings,
            RoutingTargetSelector selector) {
        var batch = structureControl.findFirstDataOfClass(NumberData.class, DefaultImpl.BATCH);
        long minBatch = batch == null ? 0L : batch.getValue().longValue();
        if (minBatch > 0) {
            long stored = structureControl.resources().getOrDefault(token.resourceType(), 0L);
            if (stored + token.amount() < minBatch) return SKIPPED;
        }

        var excluded = new HashSet<Integer>();
        excluded.add(structureControl.id());
        if (source != null && source != structureControl) excluded.add(source.id());
        var candidateSelector = RoutingTargetSelector.excluding(selector, excluded);
        var scorer = RoutingTargetScorer.fromSelector(selector);
        var router = gameCtx.networkRouter();

        boolean mergedStored = false;
        boolean tokenFullySent = false;
        while (!token.consumed()) {
            var routedPackets = router.routeFirst(structureControl, token, candidateSelector, scorer);
            if (routedPackets.isEmpty()) break;

            var routedPacket = routedPackets.getFirst();
            var route = routedPacket.routingData();
            int destId = route.destination();
            excluded.add(destId);

            var next = route.findNext(structureControl.id(), structureControl.ports()).orElse(null);
            if (next == null) continue;
            var dest = gameCtx.structure(destId);
            if (dest == null) continue;

            long freeSpace = Math.max(0L, dest.freeInventorySpace() - dest.totalIncomingAmount());
            long maxAmount = Math.min(selector.maxTransferAmount(structureControl, dest, token), freeSpace);
            if (maxAmount <= 0) continue;

            if (minBatch > 0 && !mergedStored
                    && !(structureControl.structureType() == PROCESSOR
                    && DemandCalculator.isRequestedLocally(structureControl, token.resourceType()))) {
                ResourceRouter.mergeStored(structureControl, token);
                mergedStored = true;
            }

            if (maxAmount < token.amount()) {
                var shipment = token.take(maxAmount);
                routingSettings.notifyRouted(structureControl, dest, shipment);
                structureControl.queueSend(next, new RoutedResourceToken(route, shipment), flags);
            } else {
                routingSettings.notifyRouted(structureControl, dest, token);
                structureControl.queueSend(next, routedPacket, flags);
                tokenFullySent = true;
                break;
            }
        }
        return tokenFullySent ? PROCESSED : SKIPPED;
    }

    @Override
    public void onTick(StructureControl structureControl) {
        if (!structureControl.isEnabled() || !structureControl.isHealthy()) return;
        var resources = structureControl.resources();
        if (resources.isEmpty()) return;
        var batch = structureControl.findFirstDataOfClass(NumberData.class, DefaultImpl.BATCH);
        long minBatch = batch == null ? 0L : batch.getValue().longValue();
        boolean processor = structureControl.structureType() == PROCESSOR;
        for (var type : ResourceType.VALUES) {
            long stored = resources.getOrDefault(type, 0L);
            if (stored <= 0 || stored < minBatch) continue;
            if (processor && DemandCalculator.isRequestedLocally(structureControl, type)) continue;
            var token = structureControl.obtainToken(type, stored);
            var result = onPacketReceived(structureControl, token, structureControl, 0);
            if (result == PROCESSED) return;
            boolean partiallySent = token.amount() < stored;
            structureControl.putTokenIfPossible(token);
            if (partiallySent) return;
        }
    }
}
