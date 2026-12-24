package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.network.*;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class NetworkRouterImpl extends EntitySystem implements NetworkRouter {
    private final NetworkNodeGraph nodeGraph = new NetworkNodeGraph();
    private final NetworkModel networkModel;

    public NetworkRouterImpl(GameEvents gameEvents, NetworkModel networkModel) {
        this.networkModel = networkModel;
        gameEvents.subscribe(GameEvent.StructureConnected.class, this::onStructureConnected);
        gameEvents.subscribe(GameEvent.StructureDisconnected.class, this::onStructureDisconnected);
        gameEvents.subscribe(GameEvent.StructureRemoved.class, this::onStructureRemoved);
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

    private <T extends NetworkPacket> Stream<RoutedNetworkPacket<T>> mapPackets(int structId, T packet, RoutingPredicate targetSelector) {
        return StreamSupport.stream(networkModel.getNodes().spliterator(), false)
            .filter(ctrl -> targetSelector.test(ctrl, packet))
            .map(target -> nodeGraph.route(structId, target.id()))
            .filter(Optional::isPresent)
            .map(route -> switch (packet) {
                case ResourceToken rt -> (RoutedNetworkPacket<T>) new RoutedResourceToken(route.get(), rt);
                default -> new RoutedNetworkPacket.Impl<>(route.get(), packet);
            });
    }

    @Override
    public <T extends NetworkPacket> Optional<RoutedNetworkPacket<T>> routeFirst(int structId, T packet, RoutingPredicate targetSelector) {
        return mapPackets(structId, packet, targetSelector).findFirst();
    }

    @Override
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(int structId, T packet, RoutingPredicate targetSelector) {
        return mapPackets(structId, packet, targetSelector).toList();
    }
}
