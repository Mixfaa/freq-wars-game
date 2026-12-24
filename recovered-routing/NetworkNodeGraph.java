package com.mixfa.freq_wars.internal.utils;

import com.carrotsearch.hppc.IntArrayDeque;
import com.carrotsearch.hppc.IntHashSet;
import com.carrotsearch.hppc.IntStack;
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
            this(id, new HashSet<>());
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

    public void onConnected(int firstId, int secondId) {
        findOrCreateNodes(firstId, secondId, (node1, node2) -> {
            node1.connections.add(node2);
            node2.connections.add(node1);
        });
    }

    public void onDisconnected(int firstId, int secondId) {
        findBothNodes(firstId, secondId, (node1, node2) -> {
            node1.connections.remove(node2);
            node2.connections.remove(node1);

            if (node1.connections.isEmpty())
                nodes.remove(node1);
            if (node2.connections.isEmpty())
                nodes.remove(node2);
        });
    }

    public void onRemoved(int id) {
        var iter = nodes.iterator();

        while (iter.hasNext()) {
            var node = iter.next();

            if (node.id() != id) continue;

            for (var connection : node.connections) {
                connection.connections.remove(node);
            }

            iter.remove();
            return;
        }
    }

    public int[] route(Node from, int to) {
        nodes.forEach(Node::reset);

        var history = new ArrayDeque<Node>();
        var queue = new ArrayDeque<Node>();
        queue.addLast(from);

        while (!queue.isEmpty()) {
            var node = queue.removeLast();
            if (node.id == to) {
                history.addLast(node);
                return history.stream().mapToInt(Node::id).toArray();
            }
            node.visited = true;

            var added = false;
            for (var connection : node.connections) {
                if (connection.visited) continue;
                queue.addLast(connection);
                added = true;
            }

            if (added)
                history.addLast(node);
            else if (!history.isEmpty())
                queue.addLast(history.removeLast());
        }

        return new int[]{};
    }

    public Optional<RoutingData> route(int from, int to) {
        var node1 = findNode(from);

        if (node1.isEmpty())
            return Optional.empty();

        var route = route(node1.get(), to);
        if (route.length == 0) return Optional.empty();
        return Optional.of(new RoutingData(route));
    }
}
