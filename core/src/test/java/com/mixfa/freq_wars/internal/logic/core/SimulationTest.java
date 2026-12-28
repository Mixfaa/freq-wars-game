package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.objectives.ObjectiveWorld;
import com.mixfa.freq_wars.internal.logic.objectives.Objectives;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.mixfa.freq_wars.api.core.GameConstants.TICKS_PER_SECOND;
import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.api.enumeration.StructureType.*;
import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    @Test
    void gameRouterTracksLiveConnections() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var router = simulation.game.networkRouter();
            assertSame(engine.getSystem(NetworkRouterImpl.class), router);
            var storage = engine.getSystem(CloudStorageSystem.class);
            var core = StructureComponent.mapper.get(storage.getCloudStorageEntity()).structControl;
            storage.resourcesUnsafe().put(WIRE, 100L);
            storage.resourcesUnsafe().put(PLATE, 100L);
            engine.getSystem(ResearchSystem.class).grandfather(Technology.SOLAR);
            simulation.game.deployPower(60, 64, SOLAR_ARRAY);
            simulation.game.deployPower(58, 64, SOLAR_ARRAY);
            var map = engine.getSystem(MapSystem.class);
            var relay = StructureComponent.mapper.get(map.findEntity(60, 64)).structControl;
            var target = StructureComponent.mapper.get(map.findEntity(58, 64)).structControl;
            var structures = new ArrayList<com.mixfa.freq_wars.api.network.StructureControl>();
            simulation.game.allStructures().forEach(structures::add);
            assertEquals(3, structures.size());
            assertTrue(structures.contains(core));
            assertTrue(structures.contains(relay));
            assertTrue(structures.contains(target));
            var packet = new NetworkPacket() {};
            NetworkModel.connectNodes(core, relay);
            NetworkModel.connectNodes(relay, target);
            var routes = router.routeFirst(core, packet, (source, node, candidate) -> {
                assertSame(core, source);
                assertSame(packet, candidate);
                return node == target;
            });
            assertEquals(1, routes.size());
            var routed = routes.getFirst();
            assertSame(packet, routed.packet());
            assertArrayEquals(new int[]{core.id(), relay.id(), target.id()}, routed.routingData().route());
            // The core precedes the relay in entity order, but is farther from the target.
            var nearest = router.routeFirst(target, packet, (source, node, _) -> {
                assertSame(target, source);
                assertNotSame(target, node);
                assertEquals(1, router.routeFirst(core, packet, (_, nested, _) -> nested == target).size());
                return true;
            });
            assertEquals(1, nearest.size());
            assertEquals(relay.id(), nearest.getFirst().routingData().destination());
            assertEquals(2, router.routeAll(core, packet, (_, node, _) -> node != core).size());
            NetworkModel.disconnectNodes(relay, target);
            assertTrue(router.routeFirst(core, packet, (_, node, _) -> node == target).isEmpty());
            NetworkModel.connectNodes(relay, target);
            simulation.game.removeStructure(60, 64);
            assertEquals(3, structures.size());
            var remaining = new ArrayList<com.mixfa.freq_wars.api.network.StructureControl>();
            simulation.game.allStructures().forEach(remaining::add);
            assertEquals(2, remaining.size());
            assertTrue(remaining.contains(core));
            assertTrue(remaining.contains(target));
            assertFalse(remaining.contains(relay));
            assertTrue(router.routeAll(core, packet, (_, node, _) -> node == target).isEmpty());
        }
    }

    @Test
    void swordCooldownExpiresOnTimeAcrossTickWraparound() {
        try (var simulation = new Simulation(new Engine(), (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var swings = new ArrayList<GameEvent.WeaponUsed>();
            simulation.events.subscribe(GameEvent.WeaponUsed.class, swings::add);
            long first = Long.MAX_VALUE - 1;
            simulation.events.publish(new GameEvent.AttackRequest(first));
            simulation.events.publish(new GameEvent.AttackRequest(first));
            assertEquals(1, swings.size());
            simulation.events.publish(new GameEvent.AttackRequest(first + TICKS_PER_SECOND - 1));
            assertEquals(1, swings.size());
            simulation.events.publish(new GameEvent.AttackRequest(first + TICKS_PER_SECOND));
            assertEquals(2, swings.size());
        }
    }

    @Test
    void headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            var events = new ArrayList<GameEvent>();
            var builds = simulation.events.subscribe(GameEvent.StructureBuilt.class, events::add);
            simulation.events.subscribe(GameEvent.StructureRemoved.class, events::add);
            simulation.events.subscribe(GameEvent.Researched.class, events::add);
            simulation.reset(42);
            var world = new ObjectiveWorld(engine);
            var guide = Objectives.FIRST_SOLAR;
            assertFalse(guide.evaluate(world).complete());
            assertThrows(GameException.class, () -> simulation.game.deployPower(60, 64, SOLAR_ARRAY));
            assertTrue(events.isEmpty());
            var storage = engine.getSystem(CloudStorageSystem.class);
            storage.resourcesUnsafe().put(WIRE, 69L);
            storage.resourcesUnsafe().put(PLATE, 42L);
            assertTrue(guide.evaluate(world).hint().contains("Solar energy"));
            world.research.select(Technology.SOLAR);
            for (int i = 0; i < Technology.SOLAR.seconds * TICKS_PER_SECOND; i++) simulation.tick();
            assertEquals(new GameEvent.Researched(Technology.SOLAR), events.getFirst());
            simulation.game.deployPower(60, 64, SOLAR_ARRAY);
            var node = world.find(SOLAR_ARRAY, false);
            int id = Flags.extractId(node.flags);
            assertEquals(new GameEvent.StructureBuilt(node, id, SOLAR_ARRAY, 60, 64), events.getLast());
            assertFalse(guide.evaluate(world).complete());
            assertTrue(guide.evaluate(world).hint().contains("Shift-click"));
            NetworkModel.connectNodes(StructureComponent.mapper.get(node).structControl,
                    StructureComponent.mapper.get(storage.getCloudStorageEntity()).structControl);
            simulation.tick();
            assertTrue(guide.evaluate(world).complete());
            assertEquals(170, engine.getSystem(PowerSystem.class).generation);
            node.add(new PowerComponent.Consumer(7, PowerComponent.Priority.INDUSTRIAL));
            simulation.tick();
            assertEquals(7, engine.getSystem(PowerSystem.class).demand);
            simulation.game.removeStructure(60, 64);
            assertEquals(new GameEvent.StructureRemoved(id, SOLAR_ARRAY), events.getLast());
            builds.close();
            storage.resourcesUnsafe().put(WIRE, 24L);
            storage.resourcesUnsafe().put(PLATE, 12L);
            simulation.game.deployPower(60, 64, SOLAR_ARRAY);
            simulation.reset(42);
            assertEquals(3, events.size());
            assertEquals(0, engine.getSystem(ProductionStats.class).seconds());
            assertFalse(guide.evaluate(world).complete());
        }
        assertNull(GameCtx.instance());
    }
}
