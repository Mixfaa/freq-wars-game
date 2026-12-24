package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;

import java.util.List;
import java.util.Optional;

public interface NetworkRouter {
    /** Find the closest matching destination by hop count, excluding the origin. */
    <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeFirst(
        StructureControl src, T packet, RoutingTargetSelector targetSelector);

    /**
     * Routes a broadcast to every reachable match.
     * @throws com.mixfa.freq_wars.api.GameException for resource tokens. Split the token
     *         and call {@link #routeFirst} separately for each destination.
     */
    <T extends NetworkPacket> List<RoutedNetworkPacket<T>> routeAll(
        StructureControl src, T packet, RoutingTargetSelector targetSelector);
}
