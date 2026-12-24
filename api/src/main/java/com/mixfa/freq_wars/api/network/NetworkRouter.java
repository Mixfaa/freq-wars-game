package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;

public interface NetworkRouter {
    /** Find the closest matching destination by hop count, excluding the origin. */
    <T extends NetworkPacket> Optional<RoutedNetworkPacket<T>> routeFirst(
        int structId, T packet, RoutingPredicate targetSelector);

    /**
     * Routes a broadcast to every reachable match.
     * @throws com.mixfa.freq_wars.api.GameException for resource tokens. Split the token
     *         and call {@link #routeFirst} separately for each destination.
     */
    <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
            int structId, T packet, RoutingPredicate targetSelector);
}
