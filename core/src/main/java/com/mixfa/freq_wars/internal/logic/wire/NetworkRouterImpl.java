package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.network.*;
import com.mixfa.freq_wars.api.utils.Utils;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NetworkRouterImpl extends EntitySystem implements NetworkRouter, EntityListener {
    private static final Comparator<ScoredRoute> SCORE_ORDER = Comparator
        .comparingDouble(ScoredRoute::score).reversed()
        .thenComparingInt(sr -> sr.route().length())
        .thenComparingInt(sr -> sr.target().id());

    private final NetworkNodeGraph nodeGraph = new NetworkNodeGraph();
    private final DispatchHistory dispatchHistory = new DispatchHistory();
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
        dispatchHistory.clear();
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

    private void onStructureRemoved(GameEvent.StructureRemoved event) {
        nodeGraph.onRemoved(event.id());
    }

    private void onStructureDisconnected(GameEvent.StructureDisconnected event) {
        nodeGraph.onDisconnected(event.firstId(), event.secondId());
    }

    private void onStructureConnected(GameEvent.StructureConnected event) {
        nodeGraph.onConnected(event.firstId(), event.secondId());
    }

    private record ScoredRoute(StructureControl target, RoutingData route, double score) {
    }

    @SuppressWarnings("unchecked")
    private <T extends NetworkPacket> RoutedNetworkPacket<T> wrapPacket(RoutingData route, T unwrapped) {
        return switch (unwrapped) {
            case ResourceToken rt -> (RoutedNetworkPacket<T>) new RoutedResourceToken(route, rt);
            default -> new RoutedNetworkPacket.Impl<>(route, unwrapped);
        };
    }

    @SuppressWarnings("unchecked")
    private <T extends NetworkPacket> List<ScoredRoute> findScoredRoutes(
            StructureControl src, T packet, RoutingTargetSelector targetSelector, RoutingTargetScorer scorer) {
        var effectiveScorer = scorer == null ? RoutingTargetScorer.NONE : scorer;
        var unwrapped = (T) Utils.unwrapPacket(packet);
        var reachable = nodeGraph.reachableRoutes(src.id());
        if (reachable.isEmpty()) return List.of();

        var matches = new ArrayList<ScoredRoute>();
        for (var route : reachable.values()) {
            var target = networkModel.node(route.destination());
            if (target == null || target.id() == src.id()) continue;
            if (!targetSelector.test(src, target, unwrapped)) continue;
            matches.add(new ScoredRoute(target, route, effectiveScorer.score(src, target, unwrapped)));
        }
        return matches;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeFirst(
            StructureControl src, T packet, RoutingTargetSelector targetSelector, RoutingTargetScorer scorer) {
        var effectiveScorer = scorer == null ? RoutingTargetScorer.NONE : scorer;
        var unwrapped = (T) Utils.unwrapPacket(packet);
        var reachable = nodeGraph.reachableRoutes(src.id());
        if (reachable.isEmpty()) return List.of();

        ScoredRoute best = null;
        for (var route : reachable.values()) {
            var target = networkModel.node(route.destination());
            if (target == null || target.id() == src.id()) continue;
            if (!targetSelector.test(src, target, unwrapped)) continue;
            var candidate = new ScoredRoute(target, route, effectiveScorer.score(src, target, unwrapped));
            if (best == null || SCORE_ORDER.compare(candidate, best) < 0) {
                best = candidate;
            }
        }
        return best == null ? List.of() : List.of(wrapPacket(best.route(), unwrapped));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
            StructureControl src, T packet, RoutingTargetSelector targetSelector, RoutingTargetScorer scorer) {
        if (packet instanceof ResourceToken)
            throw new GameException("Split resource tokens before routing to multiple destinations");
        var unwrapped = (T) Utils.unwrapPacket(packet);
        var matches = findScoredRoutes(src, unwrapped, targetSelector, scorer);
        if (matches.isEmpty()) return List.of();
        matches.sort(SCORE_ORDER);
        var result = new ArrayList<RoutedNetworkPacket<T>>(matches.size());
        for (var sr : matches) result.add(wrapPacket(sr.route(), unwrapped));
        return result;
    }

    @Override
    public DispatchHistory dispatchHistory() {
        return dispatchHistory;
    }
}
