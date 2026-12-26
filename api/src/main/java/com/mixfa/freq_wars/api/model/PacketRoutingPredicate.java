package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.network.StructureControl;

import java.util.Objects;

@FunctionalInterface
public interface PacketRoutingPredicate {
    RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct);

    /** Route every packet, broadcasting ordinary packets and sending resource tokens to one target. */
    static PacketRoutingPredicate allPackets() {
        return new AllPackets();
    }

    /** Route non-resource packets and let later predicates decide what to do with resource tokens. */
    static PacketRoutingPredicate nonResourcePackets() {
        return new NonResourcePackets();
    }

    /** Route packets assignable to {@code packetType}, skipping all other packets. */
    static PacketRoutingPredicate byType(Class<? extends NetworkPacket> packetType) {
        return new ByType(packetType);
    }

    record AllPackets() implements PacketRoutingPredicate {
        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return RoutingType.ROUTE;
        }
    }

    record NonResourcePackets() implements PacketRoutingPredicate {
        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return packet instanceof ResourceToken ? RoutingType.SKIP : RoutingType.ROUTE;
        }
    }

    record ByType(Class<? extends NetworkPacket> packetType) implements PacketRoutingPredicate {
        public ByType {
            Objects.requireNonNull(packetType, "packetType");
        }

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return packetType.isInstance(packet) ? RoutingType.ROUTE : RoutingType.SKIP;
        }
    }
}
