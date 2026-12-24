package com.mixfa.freq_wars.internal.utils;

import com.mixfa.freq_wars.api.model.RoutingData;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ConnectionSelectData;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.*;
import java.util.function.Predicate;

/** A live view of the network. Port order breaks ties between equally short routes. */
public final class NetworkNodeGraph {
    private final NetworkModel network;

    public NetworkNodeGraph(NetworkModel network) {
        this.network = network;
    }

    private boolean available(StructureControl node) {
        return node != null && network.node(node.id()) == node && node.isEnabled() && node.isHealthy();
    }

    private boolean allowsOutput(StructureControl from, StructureControl to) {
        return available(to) && from.findFirstDataOfClassOr(ConnectionSelectData.class,
                ConnectionSelectData.AllEnabled.instance).isEnabled(to);
    }

    public boolean canForward(StructureControlImpl from, StructureControlImpl to) {
        return available(from) && to != null && from.ports().contains(to) && allowsOutput(from, to);
    }

    public Optional<RoutingData> first(StructureControl origin, Predicate<StructureControl> matches) {
        return search(origin, matches, true).stream().findFirst();
    }

    public List<RoutingData> all(StructureControl origin, Predicate<StructureControl> matches) {
        return search(origin, matches, false);
    }

    // Keep traversal state local so selectors can safely make nested queries.
    private List<RoutingData> search(StructureControl origin, Predicate<StructureControl> matches, boolean firstOnly) {
        if (!available(origin)) return List.of();
        var results = new ArrayList<RoutingData>();
        var parents = new IdentityHashMap<StructureControl, StructureControl>();
        var queue = new ArrayDeque<StructureControl>();
        parents.put(origin, null);
        queue.add(origin);
        while (!queue.isEmpty()) {
            var current = queue.removeFirst();
            if (current != origin && matches.test(current)) {
                results.add(path(parents, current));
                if (firstOnly) break;
            }
            for (var next : current.ports()) {
                if (parents.containsKey(next) || !allowsOutput(current, next)) continue;
                parents.put(next, current);
                queue.addLast(next);
            }
        }
        return results;
    }

    private static RoutingData path(Map<StructureControl, StructureControl> parents, StructureControl target) {
        int length = 0;
        for (var n = target; n != null; n = parents.get(n)) length++;
        int[] ids = new int[length];
        for (var n = target; n != null; n = parents.get(n)) ids[--length] = n.id();
        return new RoutingData(ids);
    }
}
