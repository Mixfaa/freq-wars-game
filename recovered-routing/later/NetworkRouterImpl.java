package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.network.NetworkRouter;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class NetworkRouterImpl extends EntitySystem implements NetworkRouter {
    private NetworkNodeGraph nodeGraph = new NetworkNodeGraph();
    private final NetworkModel networkModel;

    public NetworkRouterImpl(GameEvents gameEvents, NetworkModel networkModel) {
        this.networkModel = networkModel;
        setProcessing(false);
        gameEvents.subscribe(GameEvent.StructureConnected.class, this::onStructureConnected);
        gameEvents.subscribe(GameEvent.StructureDisconnected.class, this::onStructureDisconnected);
        gameEvents.subscribe(GameEvent.StructureRemoved.class, this::onStructureRemoved);
    }

    // Loaded ports bypass connectNodes and therefore emit no connection events.
    public void rebuildFromPorts() {
        nodeGraph = new NetworkNodeGraph();
        for (var node : networkModel.getNodes())
            for (var neighbor : node.ports())
                if (node.id() < neighbor.id())
                    nodeGraph.onConnected(node.id(), neighbor.id());
    }

    private void onStructureRemoved(GameEvent.StructureRemoved structureRemoved) {
        nodeGraph.onRemoved(structureRemoved.id());
    }

    private void onStructureDisconnected(GameEvent.StructureDisconnected structureDisconnected) {
        nodeGraph.onDisconnected(structureDisconnected.firstId(), structureDisconnected.secondId());
    }

    private void onStructureConnected(GameEvent.StructureConnected structureConnected) {
        nodeGraph.onConnected(structureConnected.firstId(), structureConnected.secondId());
    }


    private <T extends NetworkPacket> Stream<RoutedNetworkPacket<T>> mapPackets(Context context, T packet, BiPredicate<StructureControl,NetworkPacket> targetSelector) {
        return StreamSupport.stream(networkModel.getNodes().spliterator(), false)
            .filter(struct -> targetSelector.test(struct, packet))
            .map(target -> nodeGraph.route(context.control().id(), target.id()))
            .filter(Optional::isPresent)
            .map(route -> {
                if (packet instanceof ResourceToken rt) return (RoutedNetworkPacket<T>)new RoutedResourceToken(route.get(), rt);
                return new RoutedNetworkPacket.Impl<>(route.get(), packet);
            });
    }

    @Override
    public <T extends NetworkPacket> Optional<RoutedNetworkPacket<T>> routeFirst(Context context, T packet, BiPredicate<StructureControl,NetworkPacket>targetSelector) {
        return mapPackets(context, packet, targetSelector).findFirst();
    }

    @Override
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(Context context, T packet, BiPredicate<StructureControl,NetworkPacket> targetSelector) {
        if (packet instanceof ResourceToken)
            throw new GameException("Use routeFirst for each resource token. Split it before sending to multiple targets.");
        return mapPackets(context, packet, targetSelector).toList();
    }
}
