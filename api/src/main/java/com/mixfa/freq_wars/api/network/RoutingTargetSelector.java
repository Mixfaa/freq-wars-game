package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;

import java.util.*;

/**
 * A session-wide, read-only test of a reachable destination. Never send or consume packets here.
 */
@FunctionalInterface
public interface RoutingTargetSelector {
    boolean test(StructureControl source, StructureControl target, NetworkPacket packet);

    /**
     * Matches every reachable destination.
     */
    static RoutingTargetSelector anyTarget() {
        return new AnyTarget();
    }

    static RoutingTargetSelector healthy() {
        return new Healthy();
    }

    static RoutingTargetSelector enabled() {
        return new Enabled();
    }

    static RoutingTargetSelector cloudStorage() {
        return new CloudStorage();
    }

    static RoutingTargetSelector byStructureType(StructureType structureType) {
        return new ByStructureType(structureType);
    }

    static FromList fromList() {
        return new FromList();
    }

    static FromList fromList(Collection<Integer> targetIds) {
        return new FromList(targetIds);
    }

    static RoutingTargetSelector all(Iterable<RoutingTargetSelector> selectors) {
        return new AllOf(selectors);
    }

    static RoutingTargetSelector any(Iterable<RoutingTargetSelector> selectors) {
        return new AnyOf(selectors);
    }

    record AnyTarget() implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return true;
        }
    }

    record Healthy() implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return target.isHealthy();
        }
    }

    record Enabled() implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return target.isEnabled();
        }
    }

    record CloudStorage() implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return target.isCloudStorage();
        }
    }

    record ByStructureType(Set<StructureType> structureTypes) implements RoutingTargetSelector {
        public ByStructureType {
            Objects.requireNonNull(structureTypes, "structureTypes");
        }

        public ByStructureType(StructureType structureType) {
            this(new HashSet<>(List.of(structureType)));
        }


        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return structureTypes.contains(target.structureType());
        }
    }

    value record AnyOf(Iterable<RoutingTargetSelector> selectors) implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            for (var selector : selectors)
                if (selector.test(source, target, packet))
                    return true;
            return false;
        }
    }

    value record AllOf(Iterable<RoutingTargetSelector> selectors) implements RoutingTargetSelector {
        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            for (var selector : selectors)
                if (!selector.test(source, target, packet))
                    return false;
            return true;
        }
    }

    /**
     * Select only the target IDs checked in the routing editor.
     */
    record FromList(Set<Integer> targetIds) implements RoutingTargetSelector {
        public FromList {
            targetIds = Set.copyOf(targetIds);
        }

        public FromList() {
            this(Set.of());
        }

        public FromList(Collection<Integer> targetIds) {
            this(new HashSet<>(targetIds));
        }

        public FromList withTarget(int targetId, boolean selected) {
            var updated = new HashSet<>(targetIds);
            if (selected) updated.add(targetId);
            else updated.remove(targetId);
            return new FromList(updated);
        }

        @Override
        public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
            return targetIds.contains(target.id());
        }
    }
}

