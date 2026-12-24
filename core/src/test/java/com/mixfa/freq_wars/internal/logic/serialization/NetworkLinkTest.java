package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.util.MapReferenceResolver;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.logic.Context;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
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
    private final NetworkModel network = new NetworkModel(tokens, new GameEvents());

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

        NetworkModel.connectNodes(a, b);
        assertThrows(GameException.class, () -> NetworkModel.connectNodes(a, b));
        NetworkModel.disconnectNodes(b, a);
        NetworkModel.disconnectNodes(b, a);
        NetworkModel.connectNodes(a, b);
        engine.removeEntity(a.entity);

        assertEquals(List.of(
                new GameEvent.StructureConnected(a.id(), b.id()),
                new GameEvent.StructureDisconnected(b.id(), a.id()),
                new GameEvent.StructureConnected(a.id(), b.id()),
                new GameEvent.StructureDisconnected(a.id(), b.id())), events);
    }

    @Test
    void fullDestinationAndRemovalKeepLinksSymmetric() {
        engine.addSystem(network);
        var hub = node(false);
        assertThrows(GameException.class, () -> NetworkModel.connectNodes(hub, hub));
        var neighbors = new java.util.ArrayList<StructureControlImpl>();
        while (hub.ports().hasFreePorts()) {
            var neighbor = node(false);
            NetworkModel.connectNodes(hub, neighbor);
            neighbors.add(neighbor);
        }
        var extra = node(false);
        assertThrows(GameException.class, () -> NetworkModel.connectNodes(extra, hub));
        assertTrue(extra.ports().isEmpty());
        engine.removeEntity(hub.entity);
        assertTrue(neighbors.stream().allMatch(n -> n.ports().isEmpty()));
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
        NetworkModel.connectNodes(node(false), storage.core);
        assertThrows(GameException.class, () -> map.removeStructure(64, 64));
        var file = dir.resolve("network").toString();
        assertTrue(saves.saveGameTo(file));
        assertTrue(saves.recover(file));
        assertSame(storage.core, network.node(savedId));
        assertEquals(1, storage.core.ports().size());
        var miner = storage.core.ports().get(0);
        assertSame(storage.core, miner.ports().get(0));
        assertSame(map.findEntity(65, 64), miner.entity);
        var context = new Context.ContextImpl(miner, _ -> {}, false);
        var routed = router.routeFirst(context, new NetworkPacket() {}, (target,_) -> target == storage.core);
        assertArrayEquals(new int[]{miner.id(), storage.core.id()}, routed.orElseThrow().routingData().route());
    }
}
