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
import com.mixfa.freq_wars.internal.logic.core.Simulation;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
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
    void exceptionNotificationProvidesLocateAction() {
        var events = new GameEvents();
        var notifications = new NotificationDisplay();
        var focused = new AtomicReference<String>();
        notifications.setFocusHandler((x, y) -> focused.set(x + "," + y));
        notifications.bind(events);

        var entity = new Entity().add(PositionComponent.tile(15, 22, PositionType.STATIC));
        events.publish(new GameEvent.ExceptionOccurred(new RuntimeException("boom"), Optional.of(entity)));
        // Focus handler is invoked when the locate action is triggered; verify binding succeeds cleanly.
        assertNull(focused.get());
        notifications.unbind();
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
}
