package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.control.PortDirection;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NetworkLinkTest {
    private final Engine engine = new Engine();
    private final EntityFactory factory = new EntityFactory();
    private final TokenTable tokens = new TokenTable();
    private final NetworkModel network = new NetworkModel(tokens, new GameEvents(), null);

    private StructureControlImpl node(boolean core) {
        return node(core, 0);
    }

    private StructureControlImpl node(boolean core, int savedId) {
        var entity = factory.createPlayerEntity(core ? Flags.CLOUD_STORAGE : Flags.SERIALIZABLE);
        if (savedId != 0) entity.flags = Flags.setId(entity.flags, savedId);
        entity.add(PositionComponent.tile(core ? 64 : 65, 64, PositionType.STATIC));
        var control = new StructureControlImpl(entity, network, null);
        entity.add(new StructureComponent(core ? StructureType.CLOUD_STORAGE : StructureType.MINER, control, null));
        engine.addEntity(entity);
        return control;
    }

    @Test
    void linkEventsReportOnlyCommittedChanges() {
        engine.addSystem(network);
        var a = node(false);
        var b = node(false);
        var events = new ArrayList<GameEvent>();
        network.getEvents().subscribe(GameEvent.StructureConnected.class, events::add);
        network.getEvents().subscribe(GameEvent.StructureDisconnected.class, events::add);

        NetworkModel.connectOneWay(a, b);
        assertThrows(GameException.class, () -> NetworkModel.connectOneWay(a, b));
        NetworkModel.disconnectOneWay(b, a); // no-op: reverse direction does not exist
        NetworkModel.disconnectOneWay(a, b);
        NetworkModel.disconnectOneWay(a, b); // no-op: already disconnected
        NetworkModel.connectNodes(a, b);
        assertThrows(GameException.class, () -> NetworkModel.connectNodes(a, b));
        engine.removeEntity(a.entity);

        assertEquals(List.of(
                new GameEvent.StructureConnected(a.id(), b.id()),
                new GameEvent.StructureDisconnected(a.id(), b.id()),
                new GameEvent.StructureConnected(a.id(), b.id()),
                new GameEvent.StructureConnected(b.id(), a.id()),
                new GameEvent.StructureDisconnected(a.id(), b.id()),
                new GameEvent.StructureDisconnected(b.id(), a.id())), events);
    }

    @Test
    void oneWayLinksTrackDirectionUpgradeAtFullCapacityAndCleanUpOnRemoval() {
        engine.addSystem(network);
        var hub = node(false);
        assertThrows(GameException.class, () -> NetworkModel.connectOneWay(hub, hub));
        var neighbors = new ArrayList<StructureControlImpl>();
        while (hub.ports().hasFreePorts()) {
            var neighbor = node(false);
            NetworkModel.connectOneWay(hub, neighbor);
            assertEquals(PortDirection.OUT, hub.ports().directionOf(neighbor));
            assertEquals(PortDirection.IN, neighbor.ports().directionOf(hub));
            assertTrue(hub.ports().canSendTo(neighbor));
            assertFalse(hub.ports().canReceiveFrom(neighbor));
            assertFalse(neighbor.ports().canSendTo(hub));
            assertTrue(neighbor.ports().canReceiveFrom(hub));
            neighbors.add(neighbor);
        }

        // Upgrading an existing one-way link to bidirectional reuses the existing port slot.
        var first = neighbors.getFirst();
        NetworkModel.connectOneWay(first, hub);
        assertEquals(PortDirection.BOTH, hub.ports().directionOf(first));
        assertEquals(PortDirection.BOTH, first.ports().directionOf(hub));
        assertEquals(hub.ports().maxPorts(), hub.ports().all().size());

        // Partial disconnect downgrades BOTH back to one-way.
        NetworkModel.disconnectOneWay(hub, first);
        assertEquals(PortDirection.IN, hub.ports().directionOf(first));
        assertEquals(PortDirection.OUT, first.ports().directionOf(hub));

        // A brand-new peer still fails when hub is at capacity.
        var extra = node(false);
        assertThrows(GameException.class, () -> NetworkModel.connectOneWay(extra, hub));
        assertTrue(extra.ports().all().isEmpty());

        // Removing hub cleans up both incoming and outgoing links on all peers.
        engine.removeEntity(hub.entity);
        assertTrue(neighbors.stream().allMatch(n -> n.ports().all().isEmpty()));
    }

    @Test
    void oneWayLinksEnforceSendAndRouteDirection() {
        engine.addSystem(network);
        var router = new NetworkRouterImpl(network.getEvents(), network);
        engine.addSystem(router);

        var a = node(false);
        var b = node(false);
        var c = node(false);
        NetworkModel.connectOneWay(a, b);
        NetworkModel.connectOneWay(b, c);

        var forward = router.routeFirst(a, new NetworkPacket() {}, (_, target, _) -> target == c);
        assertEquals(1, forward.size());
        assertArrayEquals(new int[]{a.id(), b.id(), c.id()}, forward.getFirst().routingData().route());

        var reverse = router.routeFirst(c, new NetworkPacket() {}, (_, target, _) -> target == a);
        assertTrue(reverse.isEmpty());

        assertThrows(GameException.class, () -> network.sendInstant(b, a, new NetworkPacket() {}, 0));
    }

    @Test
    void coreLinksSurviveRecovery(@TempDir Path dir) {
        var map = new MapSystem();
        var storage = new CloudStorageSystem(factory, null, network) {
            StructureControlImpl core;
            @Override public void initializeCore(int savedId) { core = node(true, savedId); }
            @Override public Entity getCloudStorageEntity() { return core.entity; }
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return core.structureComponent().resources; }
        };
        var saves = new SerializationSystem(factory, tokens, new NotificationDisplay(),
                new Kryo(new MapReferenceResolver()), map, storage);
        engine.addSystem(map);
        engine.addSystem(network);
        var router = new NetworkRouterImpl(network.getEvents(), network);
        engine.addSystem(router);
        engine.addSystem(storage);
        engine.addSystem(saves);
        map.initialize(11);
        storage.initialize(11);
        int savedId = storage.core.id();
        var sender = node(false);
        var receiver = node(false);
        var duplex = node(false);
        NetworkModel.connectOneWay(sender, storage.core);
        NetworkModel.connectOneWay(storage.core, receiver);
        NetworkModel.connectNodes(duplex, storage.core);
        network.linkRoutes().set(sender.id(), storage.core.id(), new int[]{65, 68, 64, 68});
        network.linkRoutes().set(duplex.id(), storage.core.id(), new int[]{65, 60, 64, 60});
        assertThrows(GameException.class, () -> map.removeStructure(64, 64));
        var file = dir.resolve("network").toString();
        assertTrue(saves.saveGameTo(file));
        assertTrue(saves.recover(file));
        assertSame(storage.core, network.node(savedId));
        assertEquals(3, storage.core.ports().all().size());
        assertEquals(2, storage.core.ports().inputs().size());
        assertEquals(2, storage.core.ports().outputs().size());
        assertArrayEquals(new int[]{65, 68, 64, 68}, network.linkRoutes().get(sender.id(), storage.core.id()));
        assertArrayEquals(new int[]{65, 60, 64, 60}, network.linkRoutes().get(duplex.id(), storage.core.id()));

        // Partial disconnect of bidirectional link keeps custom route; full disconnect removes it.
        NetworkModel.disconnectOneWay(network.node(duplex.id()), storage.core);
        assertTrue(network.linkRoutes().hasCustomRoute(duplex.id(), storage.core.id()));
        NetworkModel.disconnectOneWay(storage.core, network.node(duplex.id()));
        assertFalse(network.linkRoutes().hasCustomRoute(duplex.id(), storage.core.id()));
        // Reconnect duplex so subsequent assertions match the original link topology.
        NetworkModel.connectNodes(network.node(duplex.id()), storage.core);

        var restoredSender = network.node(sender.id());
        var restoredReceiver = network.node(receiver.id());
        var restoredDuplex = network.node(duplex.id());
        assertEquals(PortDirection.OUT, restoredSender.ports().directionOf(storage.core));
        assertEquals(PortDirection.IN, restoredReceiver.ports().directionOf(storage.core));
        assertEquals(PortDirection.BOTH, restoredDuplex.ports().directionOf(storage.core));

        // sender -> core -> receiver works, but receiver -> core does not.
        var routeToReceiver = router.routeFirst(restoredSender, new NetworkPacket() {}, (_, target, _) -> target == restoredReceiver);
        assertEquals(1, routeToReceiver.size());
        assertArrayEquals(new int[]{restoredSender.id(), storage.core.id(), restoredReceiver.id()},
                routeToReceiver.getFirst().routingData().route());
        assertTrue(router.routeFirst(restoredReceiver, new NetworkPacket() {}, (_, target, _) -> target == storage.core).isEmpty());
    }
}
