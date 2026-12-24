package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.nsdata.ConnectionsDependent;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.nsdata.PortObjectMap;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.PortObjectMapImpl;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.utils.IterableMapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public final class NetworkModel extends LogicIteratingSystem implements EntityListener {
    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();
    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Map<Integer, StructureControlImpl> nodes = new HashMap<>();
    private float totalTime = 0;

    private final TokenTable tokens;
    private final GameEvents events;
    private final DefaultImpl.CoreSupplier coreSupplier = new DefaultImpl.CoreSupplier();

    public NetworkModel(TokenTable tokens) {
        this(tokens, new GameEvents());
    }

    public NetworkModel(TokenTable tokens, GameEvents events) {
        super(structureComponentFamily);
        this.tokens = tokens;
        this.events = events;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(structureComponentFamily, this);
        super.addedToEngine(engine);
        reindexNodes();
    }

    public NetworkRouterImpl router() {
        return getEngine().getSystem(NetworkRouterImpl.class);
    }

    public StructureControlImpl node(int id) {
        return nodes.get(id);
    }

    public void reindexNodes() {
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

        structCmp.sentThisTick = false;
        var requestQueue = structCmp.transferRequestQueue;
        // Dispatch on a free slot so the rebuilt core never holds a pending withdrawal at save time.
        if (Flags.hasFlag(entity.flags, Flags.CLOUD_STORAGE) && requestQueue.isEmpty()
                && totalTime - structCmp.nodeLastSendTime > 1.f / structCmp.level.throughput)
            coreSupplier.supply(structCmp.structControl);
        if (requestQueue.isEmpty() || totalTime - structCmp.nodeLastSendTime <= 1.f / structCmp.level.throughput) return;

        var request = requestQueue.remove();
        try {
            request.releaseReservation();
            dispatch(structCmp.structControl, request);
        } finally {
            transferRequestPool.free(request);
            structCmp.nodeLastSendTime = totalTime;
            structCmp.sentThisTick = true;
        }
    }

    private void dispatch(StructureControlImpl owner, TransferRequest request) {
        var packet = request.packet;
        if (packet instanceof ResourceToken token && (token.consumed() || token.inventoryId() != owner.id()))
            return;
        // Links, power and output filters can change while this send waits for throughput.
        if (packet instanceof RoutedNetworkPacket<?> routed
                && !router().canDispatch(owner, request.dst, routed)) {
            router().forward(owner, routed, request.flags);
            return;
        }
        if (packet instanceof ResourceToken token) tokens.requireOwned(token).transferTo(request.dst.id());
        request.dst.receive(owner, packet, request.flags);
    }

    public void checkBeforeSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet) {
        if (packet instanceof RoutedNetworkPacket<?> routed) {
            if (routed.packet() instanceof ResourceToken && !(packet instanceof RoutedResourceToken))
                throw new GameException("Expected a routed resource token");
            if (routed.routingData().findNext(src.id()).orElse(-1) != dst.id())
                throw new GameException("Invalid routing hop");
        }
        if (packet instanceof ResourceToken token) tokens.requireOwned(token);
        if (!src.ports().contains(dst)) {
            if (packet instanceof RoutedNetworkPacket<?>) throw new GameException("Missing routing link");
            return;
        }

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
        if (packet instanceof RoutedResourceToken routed) {
            var destination = node(routed.routingData().destination());
            if (destination != null) request.reserve(destination.structureComponent(), routed);
        }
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
        if (node1.entity == node2.entity) throw new GameException("Select two different structures");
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

    public <T> PortObjectMap<T> createPortObjectMap(int structId) {
        return new PortObjectMapImpl<>();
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
            request.releaseReservation();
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
