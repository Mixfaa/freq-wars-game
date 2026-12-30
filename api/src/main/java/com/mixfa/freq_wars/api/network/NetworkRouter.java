package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;

import java.util.List;

public interface NetworkRouter {
    /** Find the best matching destination ordered by {@code scorer} descending, then hop count, excluding the origin. */
    <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeFirst(
        StructureControl src, T packet, RoutingTargetSelector targetSelector, RoutingTargetScorer scorer);

    /**
     * Routes a broadcast to every reachable match ordered by {@code scorer} descending, then hop count.
     * @throws com.mixfa.freq_wars.api.GameException for resource tokens. Split the token
     *         and call {@link #routeFirst} separately for each destination.
     */
    <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
        StructureControl src, T packet, RoutingTargetSelector targetSelector, RoutingTargetScorer scorer);

    /** Find the closest matching destination (or highest scored if {@code targetSelector} implements {@link RoutingTargetScorer}). */
    default <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeFirst(
        StructureControl src, T packet, RoutingTargetSelector targetSelector) {
        return routeFirst(src, packet, targetSelector, RoutingTargetScorer.fromSelector(targetSelector));
    }

    /** Routes a broadcast to every reachable match (scored if {@code targetSelector} implements {@link RoutingTargetScorer}). */
    default <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
        StructureControl src, T packet, RoutingTargetSelector targetSelector) {
        return routeAll(src, packet, targetSelector, RoutingTargetScorer.fromSelector(targetSelector));
    }

    /** Session-scoped delivery recency history shared by routers, scorers, and observers. */
    default DispatchHistory dispatchHistory() {
        return null;
    }
}
