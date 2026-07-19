package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.carrotsearch.hppc.IntStack;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import lombok.Getter;

import java.util.*;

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
            request.dst.receive(request.src, request.packet, request.flags);
            transferRequestPool.free(request);

            ++processedTransfers;
        }
    }

    public void send(NetworkNodeImpl src, NetworkNodeImpl dst, NetworkPacket packet, long flags) {
        var request = transferRequestPool.obtain().setup(src, dst, packet, flags);
        transferRequestQueue.add(request);
    }

    public NetworkNodeImpl addNode(Entity ent, PacketReceiveListener packetReceiveListener) {
        var node = new NetworkNodeImpl(ent, IdSeq.nextId(), packetReceiveListener, this);
        nodes.add(node);
        return node;
    }

    public void removeNode(NetworkNodeImpl node) {
        for (var nd : nodes)
            nd.ports().crossDisconnect(node);

        IdSeq.freeId(node.id());
        nodes.remove(node);
    }

    public void connectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.ports().crossConnect(node2);
    }

    public void disconnectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.ports().crossDisconnect(node2);
    }
}