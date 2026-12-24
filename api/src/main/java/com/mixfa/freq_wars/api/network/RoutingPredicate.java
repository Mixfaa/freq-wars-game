package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import java.util.function.BiPredicate;

/** A session-wide, read-only test of a reachable destination. Never send or consume packets here. */
@FunctionalInterface
public interface RoutingPredicate extends BiPredicate<StructureControl, NetworkPacket> {
    @Override
    boolean test(StructureControl target, NetworkPacket packet);
}

