package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.objectives.ObjectiveWorld;
import com.mixfa.freq_wars.internal.logic.objectives.Objectives;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.mixfa.freq_wars.api.core.GameConstants.TICKS_PER_SECOND;
import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.api.enumeration.StructureType.*;
import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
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
            assertThrows(GameException.class, () -> simulation.game.deployPower(63, 64, SOLAR_ARRAY));
            assertTrue(events.isEmpty());
            var storage = engine.getSystem(CloudStorageSystem.class);
            storage.resourcesUnsafe().put(WIRE, 69L);
            storage.resourcesUnsafe().put(PLATE, 42L);
            assertTrue(guide.evaluate(world).hint().contains("Solar energy"));
            world.research.select(Technology.SOLAR);
            for (int i = 0; i < Technology.SOLAR.seconds * TICKS_PER_SECOND; i++) simulation.tick();
            assertEquals(new GameEvent.Researched(Technology.SOLAR), events.getFirst());
            simulation.game.deployPower(63, 64, SOLAR_ARRAY);
            var node = world.find(SOLAR_ARRAY, false);
            int id = Flags.extractId(node.flags);
            assertEquals(new GameEvent.StructureBuilt(id, SOLAR_ARRAY, 63, 64), events.getLast());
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
            simulation.game.removeStructure(63, 64);
            assertEquals(new GameEvent.StructureRemoved(id, SOLAR_ARRAY), events.getLast());
            builds.close();
            storage.resourcesUnsafe().put(WIRE, 24L);
            storage.resourcesUnsafe().put(PLATE, 12L);
            simulation.game.deployPower(63, 64, SOLAR_ARRAY);
            simulation.reset(42);
            assertEquals(3, events.size());
            assertEquals(0, engine.getSystem(ProductionStats.class).seconds());
            assertFalse(guide.evaluate(world).complete());
        }
        assertNull(GameCtx.instance());
    }
}
