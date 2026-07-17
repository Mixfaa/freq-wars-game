package com.mixfa.freq_wars.internal.logic.wire.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.function.TriConsumer;

import com.badlogic.ashley.core.Entity;
import com.carrotsearch.hppc.IntStack;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.Router;

import lombok.Getter;

public final class NetworkModel {
    @Getter
    private final List<NetworkNode> nodes = new ArrayList<>();

    public List<NetworkNode> getTable() {
        return Collections.unmodifiableList(this.nodes);
    }

    private static final class IdSeq {
        private static int idSequence = 1;
        private static final IntStack freeIds = new IntStack();

        public static void freeId(int id) {
            freeIds.push(id);
        }

        public static int nextId() {
            return freeIds.isEmpty() ? idSequence++ : freeIds.pop();
        }
    }

    private NetworkModel() {
    }

    public static NetworkModel create() {
        return new NetworkModel();
    }

    public NetworkNode.SourceNode addSourceNode(Entity ent, Router router) {
        var node = new NetworkNode.SourceNode(ent, router, IdSeq.nextId());
        nodes.add(node);
        return node;
    }

    public NetworkNode.RoutingNode addRoutingNode(Entity ent, Router router) {
        var node = new NetworkNode.RoutingNode(ent, router, IdSeq.nextId());
        nodes.add(node);
        return node;
    }

    public NetworkNode.TerminatingNode addTerminatingNode(Entity ent,
            TriConsumer<Entity, ResourceType, Long> onReceiveSignal) {
        var node = new NetworkNode.TerminatingNode(ent, onReceiveSignal, IdSeq.nextId());
        nodes.add(node);
        return node;
    }

    public void removeNode(NetworkNode node) {
        for (var nd : nodes)
            nd.connections().remove(node);

        IdSeq.freeId(node.id());
        nodes.remove(node);
    }

    public void connectNodes(NetworkNode node1, NetworkNode node2) {
        node1.connections().add(node2);
        node2.connections().add(node1);
    }

    public void disconnectNodes(NetworkNode node1, NetworkNode node2) {
        node1.connections().remove(node2);
        node2.connections().remove(node1);
    }
}
