package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public final class NetworkModel extends LogicIteratingSystem implements EntityListener, InitializableSystem {
    private static final Family structureComponentFamily = Family.all(StructureComponent.class).get();
    private static final int FLUSH_INTERVAL_TICKS = 15;

    private final Pool<TransferRequest> transferRequestPool = new DefaultPool<>(TransferRequest::new);
    private final Map<Integer, StructureControlImpl> nodes = new LinkedHashMap<>();
    private final Collection<StructureControlImpl> nodesView = Collections.unmodifiableCollection(nodes.values());
    @Getter(AccessLevel.NONE)
    private final InFlightTracker inFlight = new InFlightTracker();
    private final LinkRoutes linkRoutes = new LinkRoutes();
    private final MapSystem mapSystem;
    private final TokenTable tokens;
    private final GameEvents events;

    private int flushTick = 0;
    @Getter(AccessLevel.NONE)
    private GameEvents.Subscription structureBuiltSubscription;
    @Getter(AccessLevel.NONE)
    private GameEvents.Subscription structureDisconnectedSubscription;

    public NetworkModel(TokenTable tokens, GameEvents events, MapSystem mapSystem) {
        super(structureComponentFamily);
        this.tokens = tokens;
        this.events = events;
        this.mapSystem = mapSystem;
    }

    @Override
    public void addedToEngine(Engine engine) {
        structureBuiltSubscription = events.subscribe(GameEvent.StructureBuilt.class,
            event -> NetworkTopology.connectAdjacent(mapSystem, event));
        structureDisconnectedSubscription = events.subscribe(GameEvent.StructureDisconnected.class,
            this::onStructureDisconnected);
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
        if (structureDisconnectedSubscription != null) {
            structureDisconnectedSubscription.close();
            structureDisconnectedSubscription = null;
        }
        super.removedFromEngine(engine);
    }

    @Override
    public void initialize(int seed) {
        linkRoutes.clear();
    }

    public LinkRoutes linkRoutes() {
        return linkRoutes;
    }

    private void onStructureDisconnected(GameEvent.StructureDisconnected event) {
        var first = nodes.get(event.firstId());
        var second = nodes.get(event.secondId());
        boolean stillLinked = first != null && second != null
                && (first.ports().canSendTo(second) || second.ports().canSendTo(first));
        if (!stillLinked) {
            linkRoutes.remove(event.firstId(), event.secondId());
        }
    }

    public StructureControlImpl node(int id) {
        return nodes.get(id);
    }

    public Iterable<StructureControlImpl> getNodes() {
        return nodesView;
    }

    private void reindexNodes() {
        nodes.clear();
        inFlight.clearAll();
        for (var entity : getEngine().getEntitiesFor(structureComponentFamily)) {
            var control = StructureComponent.mapper.get(entity).structControl;
            nodes.put(control.id(), control);
        }
    }

    public long incomingAmount(int targetId, ResourceType type) {
        return inFlight.incomingAmount(targetId, type);
    }

    public long totalIncomingAmount(int targetId) {
        return inFlight.totalIncomingAmount(targetId);
    }

    public int totalBackpressure() {
        int total = 0;
        for (var control : nodes.values()) {
            total += control.structureComponent().transferRequestQueue.size();
        }
        return total;
    }

    public int backpressure(Entity entity) {
        return StructureComponent.mapper.get(entity).transferRequestQueue.size();
    }

    @Override
    public void processLogic(float deltaTime) {
        flushTick = (flushTick + 1) % FLUSH_INTERVAL_TICKS;
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var structCmp = StructureComponent.mapper.get(entity);
        if (structCmp.sendCooldown > 0f) {
            structCmp.sendCooldown = Math.max(0f, structCmp.sendCooldown - deltaTime);
        }

        var requestQueue = structCmp.transferRequestQueue;
        if (requestQueue.isEmpty()) {
            if (flushTick == 0) tickHandlers(structCmp, entity);
            return;
        }

        if (structCmp.sendCooldown > 0f) return;

        var request = requestQueue.remove();
        try {
            inFlight.clear(request);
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
            structCmp.sendCooldown = 1.f / structCmp.level.throughput;
        }
    }

    private static void tickHandlers(StructureComponent structCmp, Entity entity) {
        var ctrl = structCmp.structControl;
        var handlers = ctrl.packetHandlers();
        if (handlers.length == 0 || !ctrl.isEnabled() || !ctrl.isHealthy()) return;
        for (var handler : handlers) {
            if (!handler.enabled) continue;
            try {
                handler.onTick(ctrl);
            } catch (Exception ex) {
                Utils.dispatchException(ex, entity);
            }
            if (!structCmp.transferRequestQueue.isEmpty()) return;
        }
    }

    public void checkBeforeSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet) {
        var unwrappedPacket = Utils.unwrapPacket(packet);

        if (unwrappedPacket instanceof ResourceToken rt)
            tokens.requireOwned(rt);
        if (!src.ports().canSendTo(dst))
            throw new GameException("Destination port does not exist");

        HealthComponent.checkWorking(src.entity);
        Utils.checkPacket(packet, src.id());
    }

    public void sendInstant(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        checkBeforeSend(src, dst, packet);
        var unwrappedPacket = Utils.unwrapPacket(packet);
        if (unwrappedPacket instanceof ResourceToken token) {
            tokens.requireOwned(token).transferTo(dst.id());
        }
        dst.receive(src, packet, flags);
        events.publish(new GameEvent.PacketTransferred(src.entity(), dst.entity(), resourceTypeOf(unwrappedPacket)));
    }

    public void queueSend(StructureControlImpl src, StructureControlImpl dst, NetworkPacket packet, long flags) {
        checkBeforeSend(src, dst, packet);
        var request = transferRequestPool.obtain().setup(dst, packet, flags);
        inFlight.track(request);
        src.structureComponent().transferRequestQueue.add(request);
    }

    private static Optional<ResourceType> resourceTypeOf(NetworkPacket packet) {
        return packet instanceof ResourceToken token
            ? Optional.of(token.resourceType())
            : Optional.empty();
    }

    public static void connectOneWay(StructureControlImpl src, StructureControlImpl dst) {
        NetworkTopology.connectOneWay(src, dst);
    }

    public static void connectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        NetworkTopology.connectNodes(node1, node2);
    }

    public static void disconnectOneWay(StructureControlImpl src, StructureControlImpl dst) {
        NetworkTopology.disconnectOneWay(src, dst);
    }

    public static void disconnectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        NetworkTopology.disconnectNodes(node1, node2);
    }

    @Override
    public void entityAdded(Entity entity) {
        var control = StructureComponent.mapper.get(entity).structControl;
        nodes.put(control.id(), control);
    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCtrl = StructureComponent.mapper.get(entity).structControl;
        nodes.remove(structCtrl.id(), structCtrl);
        for (var request : structCtrl.structureComponent().transferRequestQueue) {
            inFlight.clear(request);
            if (Utils.unwrapPacket(request.packet) instanceof ResourceToken token && !token.consumed()
                && token.inventoryId() == structCtrl.id()) {
                events.publish(new GameEvent.Burned(token.resourceType(), token.amount(), entity));
                token.consume();
            }
        }
        inFlight.removeTarget(structCtrl.id());
        NetworkTopology.disconnectAll(structCtrl);
        linkRoutes.removeAllFor(structCtrl.id());
    }
}
