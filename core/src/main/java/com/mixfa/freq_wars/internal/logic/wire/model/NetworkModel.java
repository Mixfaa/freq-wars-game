package com.mixfa.freq_wars.internal.logic.wire.model;

import java.util.*;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.carrotsearch.hppc.ObjectFloatHashMap;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;

import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;

@Getter
public final class NetworkModel extends LogicEntitySystem implements EntityListener {
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Queue<TransferRequest> transferRequestQueue = new ArrayDeque<>();
    private final Queue<TransferRequest> untransferedRequestQueue = new ArrayDeque<>();

    private final Set<StructureControlImpl> structureControls = Collections.newSetFromMap(new WeakHashMap<>());
    private final ObjectFloatHashMap<StructureControlImpl> nodeLastSendTime = new ObjectFloatHashMap<>();
    private float totalTime = 0;

    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();

    public int totalBackpressure() {
        return transferRequestQueue.size();
    }

    public int backpressure(Entity entity) {
        int backpressure = 0;
        for (TransferRequest transferRequest : transferRequestQueue) {

            if (transferRequest.src.entity == entity)
                ++backpressure;
        }
        return backpressure;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(structureComponentFamily, this);
    }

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
                if (request.packet instanceof ResourceToken token)
                    TokenTable.getInstance().setInventoryId(token.id(), Flags.extractId(request.dst.entity.flags));

                request.dst.receive(request.src, request.packet, request.flags);
                transferRequestPool.free(request);

                nodeLastSendTime.put(request.src, totalTime);
            } else
                untransferedRequestQueue.add(request);
        }

        transferRequestQueue.addAll(untransferedRequestQueue);
        untransferedRequestQueue.clear();
    }

    public void send(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        if (!src.ports().contains(dst))
            return;

        HealthComponent.checkWorking(src.entity);
        Utils.checkPacket(packet, src.id());

        var request = transferRequestPool.obtain().setup(src, dst, packet, flags);
        transferRequestQueue.add(request);
    }

    public Set<StructureControlImpl> getNodes() {
        return structureControls;
    }

    public void removeNode(StructureControlImpl node) {
        for (var ent : getEngine().getEntitiesFor(structureComponentFamily)) {
            var nd = StructureComponent.mapper.get(ent);
            nd.structControl.ports().disconnect(node);
        }
    }

    public void connectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().connect(node2);
        node2.ports().connect(node1);
    }

    public void disconnectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().disconnect(node2);
        node2.ports().disconnect(node1);
    }

    @Override
    public void entityAdded(Entity entity) {
        var control = StructureComponent.mapper.get(entity).structControl;
        structureControls.add(control);
    }

    @Override
    public void entityRemoved(Entity entity) {
        var control = StructureComponent.mapper.get(entity).structControl;
        structureControls.remove(control);
    }
}