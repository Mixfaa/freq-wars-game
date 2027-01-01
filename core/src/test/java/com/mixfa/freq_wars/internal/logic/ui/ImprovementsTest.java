package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.api.network.NetworkStructureLevel;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.api.utils.Utils;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.Simulation;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.objectives.ObjectiveWorld;
import com.mixfa.freq_wars.internal.logic.objectives.Objectives;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ImprovementsTest {
    @Test
    void formatEnumNameProducesConsistentReadableLabels() {
        assertEquals("Hardware scrap", Utils.formatEnumName(ResourceType.HARDWARE_SCRAP));
        assertEquals("Raw traffic", Utils.formatEnumName(ResourceType.RAW_TRAFFIC));
    }

    @Test
    void detachSettingsClonesSharedDataIndependently() {
        var factory = new EntityFactory();
        var a = factory.createPlayerEntity(0).add(PositionComponent.tile(10, 10, PositionType.STATIC));
        var b = factory.createPlayerEntity(0).add(PositionComponent.tile(12, 10, PositionType.STATIC));
        var ctrlA = new StructureControlImpl(a, null, null);
        var ctrlB = new StructureControlImpl(b, null, null);

        var num = new NetworkStructData.NumberData("Limit", "limit", 42);
        ctrlA.data().add(num);
        assertTrue(ctrlB.shareSettingsFrom(ctrlA));
        assertTrue(ctrlB.sharesSettingsWith(ctrlA));

        ctrlB.detachSettings();
        assertFalse(ctrlB.sharesSettingsWith(ctrlA));

        var clonedNum = ctrlB.findFirstDataOfClass(NetworkStructData.NumberData.class);
        assertNotNull(clonedNum);
        assertEquals(42, clonedNum.getValue());
        clonedNum.setValue(99);
        assertEquals(42, num.getValue());
    }

    @Test
    void scriptLibrarySupportsRenameAndDelete(@TempDir Path dir) throws IOException {
        var lib = new ScriptLibrary(dir);
        String created = lib.create("MyScript", "int x = 1;");
        assertEquals("MyScript.java", created);
        String renamed = lib.rename(created, "RenamedScript");
        assertEquals("RenamedScript.java", renamed);
        assertEquals("int x = 1;", lib.read(renamed));
        assertEquals(1, lib.list().size());

        lib.delete(renamed);
        assertTrue(lib.list().isEmpty());
    }

    @Test
    void exceptionNotificationProvidesNameAndLocateAction() {
        var events = new GameEvents();
        var notifications = new NotificationDisplay();
        var focused = new AtomicReference<String>();
        notifications.setFocusHandler((x, y) -> focused.set(x + "," + y));
        notifications.bind(events);

        var entity = new Entity()
                .add(PositionComponent.tile(15, 22, PositionType.STATIC))
                .add(NameComponent.named("Orion Mainframe"))
                .add(new StructureComponent(StructureType.PROCESSOR, null, null));
        events.publish(new GameEvent.ExceptionOccurred(new RuntimeException("boom"), Optional.of(entity)));

        var entries = notifications.entries();
        assertEquals(1, entries.size());
        assertTrue(entries.getFirst().message().contains("Orion Mainframe (CPU)"));
        assertTrue(entries.getFirst().message().contains("boom"));
        assertEquals(1, entries.getFirst().actions().size());
        assertEquals("Locate (15, 22)", entries.getFirst().actions().getFirst().caption());
        entries.getFirst().actions().getFirst().runSafe();
        assertEquals("15,22", focused.get());
        notifications.unbind();
    }

    @Test
    void burnedNotificationShowsStructureNameAggregatesPerStructureAndLocates() {
        var events = new GameEvents();
        var notifications = new NotificationDisplay();
        var focused = new AtomicReference<String>();
        notifications.setFocusHandler((x, y) -> focused.set(x + "," + y));
        notifications.bind(events);

        var minerA = new Entity()
                .add(PositionComponent.tile(10, 12, PositionType.STATIC))
                .add(NameComponent.named("Compile Driver"))
                .add(new StructureComponent(StructureType.MINER, null, null));
        minerA.flags = Flags.setId(0, 7);

        var minerB = new Entity()
                .add(PositionComponent.tile(20, 25, PositionType.STATIC))
                .add(NameComponent.named("Parse Bus"))
                .add(new StructureComponent(StructureType.MINER, null, null));
        minerB.flags = Flags.setId(0, 8);

        events.publish(new GameEvent.Burned(ResourceType.EXECUTABLE_CODE, 40, minerA));
        events.publish(new GameEvent.Burned(ResourceType.EXECUTABLE_CODE, 60, minerA));
        events.publish(new GameEvent.Burned(ResourceType.EXECUTABLE_CODE, 15, minerB));

        var entries = notifications.entries();
        assertEquals(2, entries.size());

        var first = entries.get(0);
        assertEquals("Resource burned", first.title());
        assertTrue(first.message().contains("Compile Driver (Drill)"));
        assertTrue(first.message().contains("100"));
        assertEquals(1, first.actions().size());
        assertEquals("Locate (10, 12)", first.actions().getFirst().caption());
        first.actions().getFirst().runSafe();
        assertEquals("10,12", focused.get());

        var second = entries.get(1);
        assertTrue(second.message().contains("Parse Bus (Drill)"));
        assertTrue(second.message().contains("15"));
        assertEquals("Locate (20, 25)", second.actions().getFirst().caption());
        second.actions().getFirst().runSafe();
        assertEquals("20,25", focused.get());
        notifications.unbind();
    }

    @Test
    void errorDisplayShowsStructureNameAndLocatesStructure() {
        var errors = new ErrorDisplay();
        var focused = new AtomicReference<String>();
        errors.setFocusHandler((x, y) -> focused.set(x + "," + y));

        var entity = new Entity()
                .add(PositionComponent.tile(33, 44, PositionType.STATIC))
                .add(NameComponent.named("Vega Core"))
                .add(new StructureComponent(StructureType.PROCESSOR, null, null));

        errors.displayError(new GameException("Not enough resources"), entity);
        assertTrue(errors.isVisible());
        assertEquals("Vega Core (CPU)", errors.structureLabel());
        assertEquals("Not enough resources", errors.message());
        var locate = errors.locateAction();
        assertNotNull(locate);
        assertEquals("Locate (33, 44)", locate.caption());
        locate.runSafe();
        assertEquals("33,44", focused.get());

        errors.displayError(new GameException("Generic error"));
        assertNull(errors.structureLabel());
        assertNull(errors.locateAction());
    }

    @Test
    void structureNotificationForControlIncludesLocateAlongsideRepairActions() {
        var notifications = new NotificationDisplay();
        var focused = new AtomicReference<String>();
        notifications.setFocusHandler((x, y) -> focused.set(x + "," + y));

        var entity = new Entity()
                .add(PositionComponent.tile(5, 9, PositionType.STATIC))
                .add(NameComponent.named("Alpha Router"))
                .add(new StructureComponent(StructureType.DATABASE, null, null));
        var control = new StructureControlImpl(entity, null, null);
        var repaired = new AtomicReference<>(false);
        notifications.addForStructure(control, "Balancing data not found",
                "Add balancing data to Alpha Router (#1)",
                com.mixfa.freq_wars.api.enumeration.NotificationType.BAD,
                java.util.List.of(new com.mixfa.freq_wars.api.RecoverableAction("Add balancing data", () -> repaired.set(true))));

        var entries = notifications.entries();
        assertEquals(1, entries.size());
        var actions = entries.getFirst().actions();
        assertEquals(2, actions.size());
        assertEquals("Add balancing data", actions.get(0).caption());
        assertEquals("Locate (5, 9)", actions.get(1).caption());
        actions.get(0).runSafe();
        assertTrue(repaired.get());
        actions.get(1).runSafe();
        assertEquals("5,9", focused.get());
    }

    @Test
    void progressionObjectivesContainAllStages() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var world = new ObjectiveWorld(engine);
            assertEquals(3, Objectives.PROGRESSION.size());
            assertSame(Objectives.FIRST_SOLAR, Objectives.PROGRESSION.getFirst());
            for (var objective : Objectives.PROGRESSION) {
                assertFalse(objective.evaluate(world).complete());
            }
        }
    }

    @Test
    void tickClockResetAndEnemySystemIsInitializable() {
        var clock = TickClock.of(5);
        assertFalse(clock.update());
        assertEquals(1, clock.ticks());
        clock.reset();
        assertEquals(0, clock.ticks());

        assertTrue(InitializableSystem.class.isAssignableFrom(EnemySystem.class));
        assertTrue(Technology.values().length >= 8);
    }

    @Test
    void upgradingMaxLevelStructureThrowsWithoutChargingResources() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var storage = engine.getSystem(CloudStorageSystem.class);
            var upgrades = engine.getSystem(StructureUpdateSystem.class);
            var core = storage.getCloudStorageEntity();
            var structCmp = StructureComponent.mapper.get(core);
            var levels = NetworkStructureLevel.values();
            structCmp.level = levels[levels.length - 1];

            storage.resourcesUnsafe().put(ResourceType.EXECUTABLE_CODE, 500L);
            storage.resourcesUnsafe().put(ResourceType.HARDWARE_SCRAP, 500L);
            storage.resourcesUnsafe().put(ResourceType.WIRE, 500L);

            assertEquals(1, upgrades.availableUpgrades(core).size());
            assertThrows(GameException.class, () -> upgrades.upgradeStruct(core, StructurePrice.STRUCTURE_UPDATE));
            assertEquals(500L, storage.resourcesUnsafe().get(ResourceType.EXECUTABLE_CODE));
            assertEquals(500L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));
            assertEquals(500L, storage.resourcesUnsafe().get(ResourceType.WIRE));
        }
    }

    @Test
    void waveNotificationIncludesSpawnerLocateAction() {
        var events = new GameEvents();
        var notifications = new NotificationDisplay();
        var focused = new AtomicReference<String>();
        notifications.setFocusHandler((x, y) -> focused.set(x + "," + y));
        notifications.bind(events);

        events.publish(new GameEvent.EmissionWaveTriggered(1, 150f, 225f, 12, 98));

        var entries = notifications.entries();
        assertEquals(1, entries.size());
        assertEquals("Wave 1 incoming", entries.getFirst().title());
        assertEquals(1, entries.getFirst().actions().size());
        assertEquals("Locate (12, 98)", entries.getFirst().actions().getFirst().caption());
        entries.getFirst().actions().getFirst().runSafe();
        assertEquals("12,98", focused.get());
        notifications.unbind();
    }

    @Test
    void playerCanRepairStructuresUsingHardwareScrapFromEvilCore() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var storage = engine.getSystem(CloudStorageSystem.class);
            var updates = engine.getSystem(StructureUpdateSystem.class);
            var map = engine.getSystem(com.mixfa.freq_wars.internal.logic.map.MapSystem.class);

            simulation.game.deployProcessor(65, 64, (_, _) -> new com.mixfa.freq_wars.api.core.Structure() {});
            simulation.game.deployProcessor(66, 64, (_, _) -> new com.mixfa.freq_wars.api.core.Structure() {});
            var proc1 = map.findEntity(65, 64);
            var proc2 = map.findEntity(66, 64);
            var health1 = HealthComponent.mapper.get(proc1);
            var health2 = HealthComponent.mapper.get(proc2);

            // Healthy structures cannot be repaired and cost 0.
            assertEquals(0L, updates.repairCost(proc1));
            assertThrows(GameException.class, () -> updates.repairStructure(proc1));

            // Break proc1 (<15% HP: 100 / 1000 -> 900 missing HP -> 9 Hardware scrap).
            health1.health = 100f;
            assertFalse(health1.isWorking());
            assertEquals(9L, updates.repairCost(proc1));
            assertEquals(1, updates.damagedStructureCount());

            // Insufficient scrap throws without changing health.
            storage.resourcesUnsafe().put(ResourceType.HARDWARE_SCRAP, 5L);
            assertThrows(GameException.class, () -> updates.repairStructure(proc1));
            assertEquals(100f, health1.health, 0.01f);
            assertEquals(5L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));

            // Enough scrap repairs proc1 to full health and deducts from Evil core.
            storage.resourcesUnsafe().put(ResourceType.HARDWARE_SCRAP, 20L);
            assertEquals(9L, updates.repairStructure(65, 64));
            assertEquals(health1.maxHealth, health1.health, 0.01f);
            assertTrue(health1.isWorking());
            assertEquals(11L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));

            // Repair all repairs multiple damaged structures in one call.
            health1.health = 750f; // 250 missing -> 3 scrap
            health2.health = 600f; // 400 missing -> 4 scrap
            assertEquals(2, updates.damagedStructureCount());
            assertEquals(7L, updates.totalRepairCost());
            assertEquals(2, updates.repairAllStructures());
            assertEquals(health1.maxHealth, health1.health, 0.01f);
            assertEquals(health2.maxHealth, health2.health, 0.01f);
            assertEquals(4L, storage.resourcesUnsafe().get(ResourceType.HARDWARE_SCRAP));
            assertEquals(0, updates.damagedStructureCount());
        }
    }
}
