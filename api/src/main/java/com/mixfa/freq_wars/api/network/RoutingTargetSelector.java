package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;

import java.util.Collection;
import java.util.function.BiPredicate;

/**
 * A session-wide, read-only test of a reachable destination. Never send or consume packets here.
 */
@FunctionalInterface
public interface RoutingTargetSelector {
    boolean test(StructureControl source, StructureControl target, NetworkPacket packet);

    static RoutingTargetSelector all(Iterable<RoutingTargetSelector> selectors) {
        return new AllOf(selectors);
    }

    static RoutingTargetSelector any(Iterable<RoutingTargetSelector> selectors) {
        return new AnyOf(selectors);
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
}

