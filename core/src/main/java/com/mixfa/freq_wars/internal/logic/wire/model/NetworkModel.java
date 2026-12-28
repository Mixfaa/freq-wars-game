package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.nsdata.ConnectionsDependent;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.IterableMapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public final class NetworkModel extends LogicIteratingSystem implements EntityListener {
    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Map<Integer, StructureControlImpl> nodes = new HashMap<>();
    private float totalTime = 0;
    private final MapSystem mapSystem;

    private final TokenTable tokens;
    private final GameEvents events;
    @Getter(AccessLevel.NONE)
    private GameEvents.Subscription structureBuiltSubscription;

    public NetworkModel(TokenTable tokens, GameEvents events, MapSystem mapSystem) {
        super(structureComponentFamily);
        this.tokens = tokens;
        this.events = events;
        this.mapSystem = mapSystem;
    }


    private void onStructureBuilt(GameEvent.StructureBuilt event) {
        var builtStruct = event.entity();
        var structControl = StructureComponent.mapper.get(builtStruct).structControl;
        var structuresAround = mapSystem.findStructuresAround(event.x(), event.y(), 1, false, StructureComponent.mapper::has);
        for (Entity structureEntity : structuresAround) {
            if (structureEntity == event.entity()) continue;
            var aroundStructControl = StructureComponent.mapper.get(structureEntity).structControl;
            connectNodes(structControl, aroundStructControl);
        }
    }

    @Override
    public void addedToEngine(Engine engine) {
        structureBuiltSubscription = events.subscribe(GameEvent.StructureBuilt.class, this::onStructureBuilt);
        engine.addEntityListener(structureComponentFamily, this);
        super.addedToEngine(engine);
        reindexNodes();
    }

    @Override
    public void removedFromEngine(Engine engine) {
        engine.removeEntityListener(this);
        if (structureBuiltSubscription != null) {
            structureBuiltSubscription.close();
            structureBuiltSubscription = null;
        }
        super.removedFromEngine(engine);
    }

    public StructureControlImpl node(int id) {
        return nodes.get(id);
    }

    private void reindexNodes() {
        nodes.clear();
        for (var control : getNodes()) nodes.put(control.id(), control);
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

        var requiredCooldown = 1.f / structCmp.level.throughput;
        if (totalTime - structCmp.nodeLastSendTime <= requiredCooldown) return;

        var request = requestQueue.remove();
        try {
            var packet = Utils.unwrapPacket(request.packet);
            if (packet instanceof ResourceToken token) {
                if (token.consumed() || token.inventoryId() != structCmp.structControl.id()) return;
                tokens.requireOwned(token).transferTo(request.dst.id());
            }
            request.dst.receive(structCmp.structControl, request.packet, request.flags);
            events.publish(new GameEvent.PacketTransferred(structCmp.structControl.entity(), request.dst.entity(),
                    resourceTypeOf(packet)));
        } finally {
            transferRequestPool.free(request);
            structCmp.nodeLastSendTime = totalTime;
        }
    }

    public void checkBeforeSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet) {
        var unwrappedPacket = Utils.unwrapPacket(packet);

        if (unwrappedPacket instanceof ResourceToken rt)
            tokens.requireOwned(rt);
        if (!src.ports().contains(dst))
            throw new GameException("Destination port does not exist");

        HealthComponent.checkWorking(src.entity);
        Utils.checkPacket(packet, src.id());
    }

    public void sendInstant(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        checkBeforeSend(src, dst, packet);
        var unwrappedPacket = Utils.unwrapPacket(packet);
        dst.receive(src, packet, flags);
        events.publish(new GameEvent.PacketTransferred(src.entity(), dst.entity(), resourceTypeOf(unwrappedPacket)));
    }

    private static Optional<ResourceType> resourceTypeOf(NetworkPacket packet) {
        return packet instanceof ResourceToken token
                ? Optional.of(token.resourceType())
                : Optional.empty();
    }

    public void queueSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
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
        if (node1.entity == node2.entity) throw new GameException("Select two different entities");
        if (!node1.ports().hasFreePorts() || !node2.ports().hasFreePorts())
            throw new GameException("No free ports");
        if (node1.ports().contains(node2) || node2.ports().contains(node1))
            throw new GameException("Already connected");
        node1.ports().connect(node2);
        node2.ports().connect(node1);
        node1.networkModel().events.publish(new GameEvent.StructureConnected(node1.id(), node2.id()));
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
        if (!node1.ports().contains(node2) && !node2.ports().contains(node1)) return;
        node1.ports().disconnect(node2);
        node2.ports().disconnect(node1);

        updateConnections(node2);
        updateConnections(node1);
        node1.networkModel().events.publish(new GameEvent.StructureDisconnected(node1.id(), node2.id()));
    }

    @Override
    public void entityAdded(Entity entity) {
        var control = StructureComponent.mapper.get(entity).structControl;
        nodes.put(control.id(), control);
    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCtrl = StructureComponent.mapper.get(entity).structControl; // get deleted node
        nodes.remove(structCtrl.id(), structCtrl);
        for (var request : structCtrl.structureComponent().transferRequestQueue) {
            if (request.packet instanceof RoutedResourceToken token && !token.consumed()
                && token.inventoryId() == structCtrl.id()) {
                events.publish(new GameEvent.Burned(token.resourceType(), token.amount()));
                token.consume();
            }
        }
        while (!structCtrl.ports().isEmpty())
            disconnectNodes(structCtrl, structCtrl.ports().get(0));
    }
}
