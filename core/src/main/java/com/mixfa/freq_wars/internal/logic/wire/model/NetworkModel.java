package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.nsdata.ConnectionsDependent;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.nsdata.PortObjectMap;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.PortObjectMapImpl;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.IterableMapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;

import java.util.ArrayDeque;
import java.util.Queue;

@Getter
public final class NetworkModel extends LogicIteratingSystem implements EntityListener {
    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Queue<TransferRequest> untransferedRequestQueue = new ArrayDeque<>(); // temp
    private float totalTime = 0;

    private final TokenTable tokens;

    public NetworkModel(TokenTable tokens) {
        super(structureComponentFamily);
        this.tokens = tokens;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(structureComponentFamily, this);
        super.addedToEngine(engine);
    }

    public int totalBackpressure() {
        var totalBackpressure = 0;
        for (Entity entity : getEngine().getEntitiesFor(structureComponentFamily))
            totalBackpressure += StructureComponent.mapper.get(entity).transferRequestQueue.size();

        return totalBackpressure;
    }

    public int backpressure(Entity entity) {
        return StructureComponent.mapper.get(entity).transferRequestQueue.size();
    }

    @Override
    public void processLogic(float deltaTime) {
        if (totalTime > 1000.f)
            totalTime -= 1000.f;

        totalTime += deltaTime;
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var structCmp = StructureComponent.mapper.get(entity);

        var requestQueue = structCmp.transferRequestQueue;
        if (requestQueue.isEmpty()) return;


        while (!requestQueue.isEmpty()) {
            var request = requestQueue.poll();

            var lastTransferredTime = structCmp.nodeLastSendTime;

            var requiredCooldown = 1.f / structCmp.level.throughput;

            if (totalTime - lastTransferredTime > requiredCooldown) {
                var shouldReceive = true;
                if (request.packet instanceof ResourceToken token) {
                    if (token.consumed())
                        shouldReceive = false;
                    else
                        tokens.requireOwned(token).transferTo(Flags.extractId(request.dst.entity.flags));
                }
                if (shouldReceive)
                    request.dst.receive(structCmp.structControl, request.packet, request.flags);

                transferRequestPool.free(request);
                structCmp.nodeLastSendTime = totalTime;
            } else
                untransferedRequestQueue.add(request);
        }

        requestQueue.addAll(untransferedRequestQueue);
        untransferedRequestQueue.clear();
    }

    public void checkBeforeSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet) {
        if (packet instanceof ResourceToken token) tokens.requireOwned(token);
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
        var request = transferRequestPool.obtain().setup(dst, packet, flags);
        src.structureComponent().transferRequestQueue.add(request);
    }

    private transient final IterableMapper<Entity, StructureControlImpl> nodesIterable = new IterableMapper<>(
            () -> getEngine().getEntitiesFor(structureComponentFamily).iterator(),
            (ent) -> StructureComponent.mapper.get(ent).structControl
    );

    public Iterable<StructureControlImpl> getNodes() {
        return nodesIterable;
    }

    public static void connectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().connect(node2);
        node2.ports().connect(node1);
    }

    private static void updateConnections(StructureControlImpl port) {
        var dataList = port.data(); // get  other node data and remove any mentions

        var connectedPorts = new int[port.ports().size()];
        var i = 0;
        for (var connection : port.ports())
            connectedPorts[i++] = connection.id();

        for (NetworkStructData networkStructData : dataList)
            if (networkStructData instanceof ConnectionsDependent cd)
                cd.updateConnections(connectedPorts);
    }

    public static void disconnectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        node1.ports().disconnect(node2);
        node2.ports().disconnect(node1);

        updateConnections(node2);
        updateConnections(node1);
    }

    public <T> PortObjectMap<T> createPortObjectMap(int structId) {
        return new PortObjectMapImpl<>();
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCtrl = StructureComponent.mapper.get(entity).structControl; // get deleted node
        for (StructureControlImpl port : structCtrl.ports())
            disconnectNodes(structCtrl, port); // disconnect from other nodes
    }
}