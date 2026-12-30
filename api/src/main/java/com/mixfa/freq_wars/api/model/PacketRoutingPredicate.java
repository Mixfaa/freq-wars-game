package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.utils.Utils;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.*;

@FunctionalInterface
public interface PacketRoutingPredicate {
    RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct);

    default String displayName() {
        return getClass().getSimpleName();
    }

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

    /**
     * Route all packets except resource tokens explicitly requested by the current structure's ResourceData.
     * Lets producers/consumers keep incoming inputs while still publishing outputs and non-resource packets.
     */
    static PacketRoutingPredicate notLocallyRequested() {
        return NotLocallyRequested.instance;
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

        @Override
        public String displayName() {
            return "All packets";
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

        @Override
        public String displayName() {
            return "Non-resource packets";
        }
    }

    final class NotLocallyRequested implements PacketRoutingPredicate {
        private NotLocallyRequested() {
        }

        public static final NotLocallyRequested instance = new NotLocallyRequested();

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            var unwrapped = Utils.unwrapPacket(packet);
            if (unwrapped instanceof ResourceToken rt) {
                var requested = currentStruct.findFirstDataOfClass(NetworkStructData.ResourceData.class,
                    data -> data.getResourceTypes().contains(rt.resourceType()));
                if (requested != null) return RoutingType.SKIP;
            }
            return RoutingType.ROUTE;
        }

        @Override
        public String displayName() {
            return "Not locally requested";
        }
    }

    final class ByResource implements PacketRoutingPredicate {
        private final Set<ResourceType> resourceTypes = new HashSet<>();

        public ByResource(ResourceType type) {
            resourceTypes.add(type);
        }

        public Set<ResourceType> resourceTypes() {
            return resourceTypes;
        }

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            packet = Utils.unwrapPacket(packet);
            if (packet instanceof ResourceToken rt) {
                return resourceTypes.contains(rt.resourceType()) ? RoutingType.ROUTE : RoutingType.SKIP;
            }
            return RoutingType.SKIP;
        }

        @Override
        public String displayName() {
            return "By resource: " + resourceTypes.stream()
                .map(Utils::formatEnumName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
        }
    }

    @Getter
    @Accessors(fluent = true)
    final class ByType implements PacketRoutingPredicate {
        private Set<Class<? extends NetworkPacket>> packetTypes;

        public ByType(Class<? extends NetworkPacket> packetType) {
            this.packetTypes = new HashSet<>();
            packetTypes.add(Objects.requireNonNull(packetType, "packetType"));
        }

        public boolean isTypeEnabled(Class<? extends NetworkPacket> packetType) {
            return packetTypes.contains(packetType);
        }

        @Override
        public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
            for (Class<? extends NetworkPacket> packetType : packetTypes)
                if (packetType.isInstance(packet))
                    return RoutingType.ROUTE;
            return RoutingType.SKIP;
        }

        @Override
        public String displayName() {
            return "By type: " + packetTypes.stream()
                .map(Class::getSimpleName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
        }

    
        public static final List<Class<? extends NetworkPacket>> availableTypes = List.of(
            ResourceToken.class,
            RadarEvent.class
        );

    }
}
