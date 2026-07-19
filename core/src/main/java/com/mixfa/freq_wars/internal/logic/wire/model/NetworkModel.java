package com.mixfa.freq_wars.internal.logic.wire.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.carrotsearch.hppc.IntStack;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

import lombok.Getter;

@Getter
public final class NetworkModel extends LogicEntitySystem {
    private final List<NetworkNodeImpl> nodes = new ArrayList<>();
    private final List<NetworkNodeImpl> table = Collections.unmodifiableList(nodes);
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Queue<TransferRequest> transferRequestQueue = new ArrayDeque<>();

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

    @Override
    public void processLogic(float deltaTime) {
        var processedTransfers = 0;

        while (processedTransfers < 15 && !transferRequestQueue.isEmpty()) {
            var request = transferRequestQueue.poll();
            request.dst.receive(request.src, request.token, request.flags);
            transferRequestPool.free(request);

            ++processedTransfers;
        }
    }

    public void send(NetworkNodeImpl src, NetworkNodeImpl dst, ResourceTokenImpl token, long flags) {
        var request = transferRequestPool.obtain().setup(src, dst, token, flags);
        transferRequestQueue.add(request);
    }

    public NetworkNodeImpl addNode(Entity ent, TokenReceiveListener tokenReceiveListener) {
        var node = new NetworkNodeImpl(ent, IdSeq.nextId(), tokenReceiveListener, this);
        nodes.add(node);
        return node;
    }

    public void removeNode(NetworkNodeImpl node) {
        for (var nd : nodes)
            nd.connections().remove(node);

        IdSeq.freeId(node.id());
        nodes.remove(node);
    }

    public void connectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.connections().add(node2);
        node2.connections().add(node1);
    }

    public void disconnectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.connections().remove(node2);
        node2.connections().remove(node1);
    }
}
