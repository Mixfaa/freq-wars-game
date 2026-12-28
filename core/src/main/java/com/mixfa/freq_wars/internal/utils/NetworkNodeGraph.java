package com.mixfa.freq_wars.internal.utils;

import com.mixfa.freq_wars.api.model.RoutingData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;
import java.util.function.BiConsumer;

public class NetworkNodeGraph {
    @RequiredArgsConstructor
    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class Node {
        private final int id;
        private final Set<Node> connections;
        private boolean visited = false;

        public Node(int id) {
            this(id, new LinkedHashSet<>());
        }

        public void reset() {
            visited = false;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Node node)) return false;
            return id == node.id;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "Node{" +
                "id=" + id +
                '}';
        }
    }

    private final Set<Node> nodes = new HashSet<>();

    public void clear() {
        nodes.clear();
    }

    public boolean findBothNodes(int firstId, int secondId, BiConsumer<Node, Node> consumer) {
        Node firstNode = null;
        Node secondNode = null;
        for (var node : nodes) {
            if (node.id() == firstId)
                firstNode = node;
            if (node.id() == secondId)
                secondNode = node;

            if (firstNode != null && secondNode != null) break;
        }

        if (firstNode != null && secondNode != null) {
            consumer.accept(firstNode, secondNode);
            return true;
        }

        return false;
    }

    public void findOrCreateNodes(int firstId, int secondId, BiConsumer<Node, Node> consumer) {
        Node firstNode = null;
        Node secondNode = null;
        for (var node : nodes) {
            if (node.id() == firstId)
                firstNode = node;
            else if (node.id() == secondId)
                secondNode = node;

            if (firstNode != null && secondNode != null) break;
        }

        if (firstNode == null) {
            firstNode = new Node(firstId);
            nodes.add(firstNode);
        }
        if (secondNode == null) {
            secondNode = new Node(secondId);
            nodes.add(secondNode);
        }

        consumer.accept(firstNode, secondNode);
    }

    public Optional<Node> findNode(int id) {
        for (var node : nodes)
            if (node.id() == id)
                return Optional.of(node);
        return Optional.empty();
    }

    public void onConnected(int fromId, int toId) {
        findOrCreateNodes(fromId, toId, (from, to) -> from.connections.add(to));
    }

    private void pruneIfIsolated(Node candidate) {
        if (!candidate.connections.isEmpty()) return;
        for (var node : nodes) {
            if (node != candidate && node.connections.contains(candidate)) return;
        }
        nodes.remove(candidate);
    }

    public void onDisconnected(int fromId, int toId) {
        findBothNodes(fromId, toId, (from, to) -> {
            from.connections.remove(to);
            pruneIfIsolated(from);
            pruneIfIsolated(to);
        });
    }

    public void onRemoved(int id) {
        Node removed = null;
        for (var node : nodes) {
            if (node.id() == id) {
                removed = node;
                break;
            }
        }
        if (removed == null) return;

        nodes.remove(removed);
        for (var node : nodes) {
            node.connections.remove(removed);
        }
    }

    public int[] route(Node from, int to) {
        // Local search state keeps nested and subsequent searches independent.
        var parents = new HashMap<Node, Node>();
        var queue = new ArrayDeque<Node>();
        parents.put(from, null);
        queue.addLast(from);

        while (!queue.isEmpty()) {
            var node = queue.removeFirst();
            if (node.id == to) {
                var path = new ArrayDeque<Node>();
                for (var hop = node; hop != null; hop = parents.get(hop)) path.addFirst(hop);
                return path.stream().mapToInt(Node::id).toArray();
            }
            for (var connection : node.connections) {
                if (parents.containsKey(connection)) continue;
                parents.put(connection, node);
                queue.addLast(connection);
            }
        }

        return new int[]{};
    }

    public Optional<RoutingData> route(int from, int to) {
        if (from == to) return Optional.empty();
        var node1 = findNode(from);

        if (node1.isEmpty())
            return Optional.empty();

        var route = route(node1.get(), to);
        if (route.length == 0) return Optional.empty();
        return Optional.of(new RoutingData(route));
    }
}
