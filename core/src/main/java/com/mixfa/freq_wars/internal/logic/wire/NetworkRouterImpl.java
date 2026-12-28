package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.network.*;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;

import java.util.List;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class NetworkRouterImpl extends EntitySystem implements NetworkRouter, EntityListener {
    private final NetworkNodeGraph nodeGraph = new NetworkNodeGraph();
    private final GameEvents gameEvents;
    private final NetworkModel networkModel;
    private GameEvents.Subscription connectedSubscription;
    private GameEvents.Subscription disconnectedSubscription;
    private GameEvents.Subscription removedSubscription;

    public NetworkRouterImpl(GameEvents gameEvents, NetworkModel networkModel) {
        this.gameEvents = gameEvents;
        this.networkModel = networkModel;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        connectedSubscription = gameEvents.subscribe(GameEvent.StructureConnected.class, this::onStructureConnected);
        disconnectedSubscription = gameEvents.subscribe(GameEvent.StructureDisconnected.class, this::onStructureDisconnected);
        removedSubscription = gameEvents.subscribe(GameEvent.StructureRemoved.class, this::onStructureRemoved);
        nodeGraph.clear();
        var structures = Family.all(StructureComponent.class).get();
        engine.addEntityListener(structures, this);
        for (var entity : engine.getEntitiesFor(structures)) entityAdded(entity);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        engine.removeEntityListener(this);
        closeSubscriptions();
        super.removedFromEngine(engine);
    }

    private void closeSubscriptions() {
        if (connectedSubscription != null) {
            connectedSubscription.close();
            connectedSubscription = null;
        }
        if (disconnectedSubscription != null) {
            disconnectedSubscription.close();
            disconnectedSubscription = null;
        }
        if (removedSubscription != null) {
            removedSubscription.close();
            removedSubscription = null;
        }
    }

    @Override
    public void entityAdded(Entity entity) {
        // Restored structures already have ports and do not emit connection events.
        var control = StructureComponent.mapper.get(entity).structControl;
        for (var out : control.ports().outputs()) nodeGraph.onConnected(control.id(), out.id());
        for (var in : control.ports().inputs()) nodeGraph.onConnected(in.id(), control.id());
    }

    @Override
    public void entityRemoved(Entity entity) {
        nodeGraph.onRemoved(StructureComponent.mapper.get(entity).structControl.id());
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

    private <T extends NetworkPacket> Stream<RoutedNetworkPacket<T>> mapPackets(StructureControl src, T packet, RoutingTargetSelector targetSelector) {
        // Ashley reuses iterators. Finish the snapshot before predicates can start nested searches.
        var nodes = StreamSupport.stream(networkModel.getNodes().spliterator(), false).toList();
        return nodes.stream()
            .filter(ctrl -> ctrl.id() != src.id() && targetSelector.test(src, ctrl, packet))
            .map(target -> nodeGraph.route(src.id(), target.id()))
            .flatMap(Optional::stream)
            .sorted(Comparator.comparingInt(RoutingData::length))
            .map(route -> switch (packet) {
                case ResourceToken rt -> (RoutedNetworkPacket<T>) new RoutedResourceToken(route, rt);
                default -> new RoutedNetworkPacket.Impl<>(route, packet);
            });
    }

    @Override
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeFirst(StructureControl src, T packet, RoutingTargetSelector targetSelector) {
        return mapPackets(src, packet, targetSelector).findFirst().map(List::of).orElse(List.of());
    }

    @Override
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(StructureControl src, T packet, RoutingTargetSelector targetSelector) {
        if (packet instanceof ResourceToken)
            throw new GameException("Split resource tokens before routing to multiple destinations");
        return mapPackets(src, packet, targetSelector).toList();
    }
}
