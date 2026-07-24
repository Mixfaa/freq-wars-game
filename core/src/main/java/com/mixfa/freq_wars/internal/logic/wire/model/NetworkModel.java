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
import com.carrotsearch.hppc.ObjectFloatHashMap;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;

import lombok.Getter;

@Getter
public final class NetworkModel extends LogicEntitySystem {
    private final List<NetworkNodeImpl> nodes = new ArrayList<>();
    private final List<NetworkNodeImpl> table = Collections.unmodifiableList(nodes);
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Queue<TransferRequest> transferRequestQueue = new ArrayDeque<>();
    private final Queue<TransferRequest> untransferedRequestQueue = new ArrayDeque<>();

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

    private final ObjectFloatHashMap<NetworkNodeImpl> nodeLastSendTime = new ObjectFloatHashMap<>();
    private float totalTime = 0;

    @Override
    public void processLogic(float deltaTime) {
        if (totalTime > 1000.f)
            totalTime -= 1000.f;

        totalTime += deltaTime;

        while (!transferRequestQueue.isEmpty()) {
            var request = transferRequestQueue.poll();

            var lastTransferredTime = nodeLastSendTime.getOrDefault(request.src, 0);

            var requiredCooldown = 1.f / request.src.structureLevel().throughput;

            if (totalTime - lastTransferredTime > requiredCooldown) {
                request.dst.receive(request.src, request.packet, request.flags);
                transferRequestPool.free(request);

                nodeLastSendTime.put(request.src, totalTime);
            } else
                untransferedRequestQueue.add(request);
        }

        transferRequestQueue.addAll(untransferedRequestQueue);
        untransferedRequestQueue.clear();
    }

    public void send(NetworkNodeImpl src, NetworkNodeImpl dst, NetworkPacket packet, long flags) {
        var request = transferRequestPool.obtain().setup(src, dst, packet, flags);
        transferRequestQueue.add(request);
    }

    public NetworkNodeImpl addNode(Entity ent, NetworkPacketListener networkPacketListener) {
        var node = new NetworkNodeImpl(ent, IdSeq.nextId(), networkPacketListener, this);
        nodes.add(node);
        return node;
    }

    public void removeNode(NetworkNodeImpl node) {
        for (var nd : nodes)
            nd.ports().disconnect(node);

        IdSeq.freeId(node.id());
        nodes.remove(node);
    }

    public void connectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.ports().connect(node2);
    }

    public void disconnectNodes(NetworkNodeImpl node1, NetworkNodeImpl node2) {
        node1.ports().disconnect(node2);
    }
}