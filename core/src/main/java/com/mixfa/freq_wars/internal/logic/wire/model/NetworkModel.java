package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.carrotsearch.hppc.IntObjectHashMap;
import com.carrotsearch.hppc.ObjectFloatHashMap;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.nsdata.PortObjectMap;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.PortObjectMapImpl;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.IterableMapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

@Getter
public final class NetworkModel extends LogicEntitySystem implements EntityListener {
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Queue<TransferRequest> transferRequestQueue = new ArrayDeque<>();
    private final Queue<TransferRequest> untransferedRequestQueue = new ArrayDeque<>();
    private final IntObjectHashMap<List<PortObjectMapImpl<?>>> portObjectMaps = new IntObjectHashMap<>();

    private final ObjectFloatHashMap<StructureControlImpl> nodeLastSendTime = new ObjectFloatHashMap<>();
    private float totalTime = 0;

    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();

    public int totalBackpressure() {
        return transferRequestQueue.size();
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(StructureComponent.class).get(), this);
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
    public void processLogic(float deltaTime) {
        if (totalTime > 1000.f)
            totalTime -= 1000.f;

        totalTime += deltaTime;

        while (!transferRequestQueue.isEmpty()) {
            var request = transferRequestQueue.poll();

            var lastTransferredTime = nodeLastSendTime.getOrDefault(request.src, 0);

            var requiredCooldown = 1.f / request.src.structureLevel().throughput;

            if (totalTime - lastTransferredTime > requiredCooldown) {
                var shouldReceive = true;
                if (request.packet instanceof ResourceToken token) {
                    if (token.consumed())
                        shouldReceive = false;
                    else
                        TokenTable.getInstance().setInventoryId(token.id(), Flags.extractId(request.dst.entity.flags));
                }
                if (shouldReceive)
                    request.dst.receive(request.src, request.packet, request.flags);

                transferRequestPool.free(request);
                nodeLastSendTime.put(request.src, totalTime);
            } else
                untransferedRequestQueue.add(request);
        }

        transferRequestQueue.addAll(untransferedRequestQueue);
        untransferedRequestQueue.clear();
    }

    public void checkBeforeSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet) {
        if (!src.ports().contains(dst))
            return;

        HealthComponent.checkWorking(src.entity);
        Utils.checkPacket(packet, src.id());
    }

    public void sendInstant(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        checkBeforeSend(src, dst, packet);
        dst.receive(src, packet, flags);
    }

    public void send(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        checkBeforeSend(src, dst, packet);
        var request = transferRequestPool.obtain().setup(src, dst, packet, flags);
        transferRequestQueue.add(request);
    }

    private transient final IterableMapper<Entity, StructureControlImpl> nodesIterable = new IterableMapper<>(
            () -> getEngine().getEntitiesFor(structureComponentFamily).iterator(),
            (ent) -> StructureComponent.mapper.get(ent).structControl
    );

    public Iterable<StructureControlImpl> getNodes() {
        return nodesIterable;
    }

    public void connectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().connect(node2);
        node2.ports().connect(node1);
    }

    public void disconnectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().disconnect(node2);
        node2.ports().disconnect(node1);
    }

    public void onPortObjectMapDeserialized(int structId, PortObjectMapImpl<?> portObjectMap) {
        var contains = portObjectMaps.containsKey(structId);
        if (contains) {
            portObjectMaps.get(structId).add(portObjectMap);
        } else {
            var list = new ArrayList<PortObjectMapImpl<?>>();
            list.add(portObjectMap);
            portObjectMaps.put(structId, list);
        }
    }

    public <T> PortObjectMap<T> createPortObjectMap(int structId) {
        var map = new PortObjectMapImpl<T>();

        var contains = portObjectMaps.containsKey(structId);
        if (contains) {
            portObjectMaps.get(structId).add(map);
        } else {
            portObjectMaps.put(structId, new ArrayList<>() {{
                add(map);
            }});
        }
        return map;
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        portObjectMaps.remove(Flags.extractId(entity.flags));

        var structCmp = StructureComponent.mapper.get(entity);
        var entities = getEngine().getEntitiesFor(structureComponentFamily);
        for (var ent : entities) {
            var nd = StructureComponent.mapper.get(ent);
            nd.structControl.ports().disconnect(structCmp.structControl);
            portObjectMaps.getOrDefault(structCmp.structControl.id(), List.of()).forEach(portObjectMap -> portObjectMap.updatePorts(structCmp.structControl.ports()));
        }
    }
}