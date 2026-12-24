package com.mixfa.freq_wars.internal.logic.wire;

import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.network.*;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;

@Slf4j
public final class NetworkRouterImpl extends EntitySystem implements NetworkRouter {
    private final NetworkNodeGraph graph;
    private final Function<String, RoutingPredicate> selectorLookup;

    public NetworkRouterImpl(NetworkModel network, Function<String, RoutingPredicate> selectorLookup) {
        graph = new NetworkNodeGraph(network);
        this.selectorLookup = selectorLookup;
        setProcessing(false);
    }

    private static void checkOriginal(NetworkPacket packet) {
        if (packet instanceof RoutedNetworkPacket<?>)
            throw new GameException("Route the original packet, not a routed packet");
    }

    @SuppressWarnings("unchecked")
    private static <T extends NetworkPacket> RoutedNetworkPacket<T> wrap(RoutingData route, T packet) {
        if (packet instanceof ResourceToken token)
            return (RoutedNetworkPacket<T>) new RoutedResourceToken(route, token);
        return new RoutedNetworkPacket.Impl<>(route, packet);
    }

    @Override
    public <T extends NetworkPacket> Optional<RoutedNetworkPacket<T>> routeFirst(
            Context context, T packet, BiPredicate<StructureControl, NetworkPacket> selector) {
        checkOriginal(packet);
        return graph.first(context.control(), node -> selector.test(node, packet))
                .map(path -> wrap(path, packet));
    }

    @Override
    public <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
            Context context, T packet, BiPredicate<StructureControl, NetworkPacket> selector) {
        if (packet instanceof ResourceToken)
            throw new GameException("Use routeFirst for each resource token. Split it before sending to multiple targets.");
        checkOriginal(packet);
        return graph.all(context.control(), node -> selector.test(node, packet)).stream()
                .map(path -> wrap(path, packet)).toList();
    }

    public boolean tryRoute(StructureControlImpl origin, NetworkPacket packet, long flags) {
        var selector = selectorLookup.apply(origin.routing().selector());
        if (selector == null) return false;

        Optional<RoutingData> route;
        try {
            route = graph.first(origin, node -> selector.test(node, packet));
        } catch (RuntimeException ex) {
            if (GameCtx.logger() != null) GameCtx.logger().logException(ex);
            else log.warn("Routing selector failed at structure {}", origin.id(), ex);
            return false;
        }
        if (route.isEmpty()) return false;
        send(origin, route.get(), packet, flags);
        return true;
    }

    private void send(StructureControlImpl origin, RoutingData path, NetworkPacket packet, long flags) {
        var next = path.findNext(origin.id(), origin.ports()).orElseThrow();
        origin.send(next, wrap(path, packet), flags);
    }

    public boolean canDispatch(StructureControlImpl from, StructureControlImpl to, RoutedNetworkPacket<?> routed) {
        return routed.routingData().findNext(from.id()).orElse(-1) == to.id() && graph.canForward(from, to);
    }

    /** A failed hop may change the path, never the destination. */
    public void forward(StructureControlImpl current, RoutedNetworkPacket<?> routed, long flags) {
        var path = routed.routingData();
        var nextId = path.findNext(current.id());
        if (nextId.isPresent()) {
            var next = current.ports().findById(nextId.getAsInt());
            if (graph.canForward(current, next)) {
                current.send(next, routed, flags);
                return;
            }
            var alternate = graph.first(current, target -> path.isDestination(target.id()));
            if (alternate.isPresent()) {
                send(current, alternate.get(), routed.packet(), flags);
                return;
            }
        }
        if (routed.packet() instanceof ResourceToken token) current.putTokenIfPossible(token);
    }
}
