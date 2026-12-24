package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.network.StructureControl;

@FunctionalInterface
public interface PacketRoutingPredicate {
    RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct);
}
