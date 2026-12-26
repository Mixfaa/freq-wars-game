package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.utils.Utils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@FunctionalInterface
public interface PacketRoutingPredicate {
    RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct);

    /**
     * Route every packet, broadcasting ordinary packets and sending resource tokens to one target.
     */
    static PacketRoutingPredicate allPackets() {
        return AllPackets.instance;
    }

    /**
     * Route non-resource packets and let later predicates decide what to do with resource tokens.
     */
    static PacketRoutingPredicate nonResourcePackets() {
        return NonResourcePackets.instance;
    }

    static ByResource byResourceType(ResourceType resourceType) {
        return new ByResource(resourceType);
    }

    /**
     * Route packets assignable to {@code packetType}, skipping all other packets.
     */
    static PacketRoutingPredicate byType(Class<? extends NetworkPacket> packetType) {
        return new ByType(packetType);
    }

    final class AllPackets implements PacketRoutingPredicate {
        private AllPackets() {
        }

        public static final AllPackets instance = new AllPackets();

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return RoutingType.ROUTE;
        }
    }

    final class NonResourcePackets implements PacketRoutingPredicate {
        private NonResourcePackets() {
        }

        public static final NonResourcePackets instance = new NonResourcePackets();

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return packet instanceof ResourceToken ? RoutingType.SKIP : RoutingType.ROUTE;
        }
    }

    final class ByResource implements PacketRoutingPredicate {
        private final Set<ResourceType> resourceTypes = new HashSet<>();

        public ByResource(ResourceType type) {
            resourceTypes.add(type);
        }

        public Set<ResourceType> resourceTypes() {
            return Set.copyOf(resourceTypes);
        }

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            packet = Utils.unwrap(packet);
            if (packet instanceof ResourceToken rt) {
                return resourceTypes.contains(rt.resourceType()) ? RoutingType.ROUTE : RoutingType.SKIP;
            }
            return RoutingType.SKIP;
        }
    }

    final class ByType implements PacketRoutingPredicate {
        public Class<? extends NetworkPacket> packetType;

        public ByType(Class<? extends NetworkPacket> packetType) {
            this.packetType = Objects.requireNonNull(packetType, "packetType");
        }

        public Class<? extends NetworkPacket> packetType() {
            return packetType;
        }

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            return packetType.isInstance(packet) ? RoutingType.ROUTE : RoutingType.SKIP;
        }
    }
}
