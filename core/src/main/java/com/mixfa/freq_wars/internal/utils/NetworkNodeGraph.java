package com.mixfa.freq_wars.internal.utils;

import com.carrotsearch.hppc.IntObjectHashMap;
import com.mixfa.freq_wars.api.model.RoutingData;

import java.util.*;

/**
 * Directed network adjacency graph with O(1) node lookup and cached single-source BFS shortest paths.
 * Cached path tables are invalidated automatically on every topology change.
 */
public class NetworkNodeGraph {
    private static final class Node {
        final int id;
        final Set<Node> connections = new LinkedHashSet<>();

        Node(int id) {
            this.id = id;
        }
    }

    private final IntObjectHashMap<Node> nodes = new IntObjectHashMap<>();
    private final IntObjectHashMap<Map<Integer, RoutingData>> routeCache = new IntObjectHashMap<>();

    public void clear() {
        nodes.clear();
        routeCache.clear();
    }

    public void onConnected(int fromId, int toId) {
        var from = getOrCreate(fromId);
        var to = getOrCreate(toId);
        if (from.connections.add(to)) {
            routeCache.clear();
        }
    }

    public void onDisconnected(int fromId, int toId) {
        var from = nodes.get(fromId);
        var to = nodes.get(toId);
        if (from == null || to == null) return;
        if (from.connections.remove(to)) {
            routeCache.clear();
            pruneIfIsolated(from);
            pruneIfIsolated(to);
        }
    }

    public void onRemoved(int id) {
        var removed = nodes.remove(id);
        if (removed == null) return;
        routeCache.clear();
        for (var cursor : nodes) {
            cursor.value.connections.remove(removed);
        }
    }

    /**
     * Returns an unmodifiable map of {@code targetId -> shortest RoutingData} for every node reachable from {@code fromId}
     * (excluding {@code fromId} itself), ordered by hop count and connection order.
     */
    public Map<Integer, RoutingData> reachableRoutes(int fromId) {
        var cached = routeCache.get(fromId);
        if (cached != null) return cached;

        var start = nodes.get(fromId);
        if (start == null || start.connections.isEmpty()) return Map.of();

        var parents = new HashMap<Node, Node>();
        var queue = new ArrayDeque<Node>();
        var routes = new LinkedHashMap<Integer, RoutingData>();
        parents.put(start, null);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            var current = queue.removeFirst();
            if (current != start) {
                routes.put(current.id, buildRoute(current, parents));
            }
            for (var neighbor : current.connections) {
                if (parents.containsKey(neighbor)) continue;
                parents.put(neighbor, current);
                queue.addLast(neighbor);
            }
        }

        var immutable = Collections.unmodifiableMap(routes);
        routeCache.put(fromId, immutable);
        return immutable;
    }

    public Optional<RoutingData> route(int from, int to) {
        if (from == to) return Optional.empty();
        return Optional.ofNullable(reachableRoutes(from).get(to));
    }

    private Node getOrCreate(int id) {
        var node = nodes.get(id);
        if (node == null) {
            node = new Node(id);
            nodes.put(id, node);
        }
        return node;
    }

    private void pruneIfIsolated(Node candidate) {
        if (!candidate.connections.isEmpty()) return;
        for (var cursor : nodes) {
            if (cursor.value != candidate && cursor.value.connections.contains(candidate)) return;
        }
        nodes.remove(candidate.id);
    }

    private static RoutingData buildRoute(Node target, Map<Node, Node> parents) {
        int len = 0;
        for (var hop = target; hop != null; hop = parents.get(hop)) len++;
        int[] path = new int[len];
        int i = len - 1;
        for (var hop = target; hop != null; hop = parents.get(hop)) path[i--] = hop.id;
        return new RoutingData(path);
    }
}
