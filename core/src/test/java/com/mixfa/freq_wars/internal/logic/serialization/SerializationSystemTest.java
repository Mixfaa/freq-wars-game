package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.esotericsoftware.kryo.Kryo;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.JShellNameClassResolver;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SerializationSystemTest {
    @Test
    void canLoadCoreStockFromBeforeResourcesWereRetired(@TempDir Path dir) throws Exception {
        var engine = new Engine();
        var inventory = new HashMap<ResourceType, Long>();
        var entities = new EntityFactory();
        var storage = new CloudStorageSystem(entities, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return inventory; }
        };
        var writer = new Kryo();
        writer.setRegistrationRequired(false);
        writer.setReferences(true);
        writer.addDefaultSerializer(ResourceType.class,
                new com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer(ResourceType.class) {
                    @Override public void write(Kryo kryo, com.esotericsoftware.kryo.io.Output output, Enum value) {
                        // Encode two keys with the old wire IDs for ferro-titanium and energy cells.
                        if (value == ResourceType.METADATA) output.writeVarInt(14, true);
                        else if (value == ResourceType.MALWARE) output.writeVarInt(22, true);
                        else super.write(kryo, output, value);
                    }
                });
        var save = dir.resolve("legacy");
        try (var output = new com.esotericsoftware.kryo.io.Output(Files.newOutputStream(save))) {
            output.writeInt(42);
            output.writeInt(1);
            writer.writeClassAndObject(output, new HashMap<>(Map.of(ResourceType.METADATA, 500L,
                    ResourceType.MALWARE, 500L, ResourceType.RADAR_PULSE, 500L, ResourceType.RAW_TRAFFIC, 27L)));
            output.writeInt(0);
        }
        var system = new SerializationSystem(entities, new TokenTable(), new NotificationDisplay(),
                new Kryo(new com.esotericsoftware.kryo.util.MapReferenceResolver()), new MapSystem(), storage);
        engine.addSystem(system);
        assertTrue(system.recover(save.toString()));
        assertEquals(Map.of(ResourceType.RAW_TRAFFIC, 27L), inventory);
    }

    @Test
    void truncatedSavePreservesLiveStateAndAllowsRetry(@TempDir Path dir) throws Exception {
        var engine = new Engine();
        var inventory = new HashMap<ResourceType, Long>();
        var entities = new EntityFactory();
        var storage = new CloudStorageSystem(entities, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return inventory; }
        };
        var resolver = new JShellNameClassResolver(ClassLoader.getPlatformClassLoader(), Map.of());
        var system = new SerializationSystem(entities, new TokenTable(), new NotificationDisplay(), new Kryo(resolver, new com.esotericsoftware.kryo.util.MapReferenceResolver()), new MapSystem(), storage);
        engine.addSystem(system);
        var resource = ResourceType.RADAR_PULSE;
        inventory.put(resource, 123L);
        var entity = entities.createPlayerEntity(Flags.SERIALIZABLE);
        var health = new HealthComponent(80, 100);
        engine.addEntity(entity.add(health));
        var good = dir.resolve("good");
        assertTrue(system.saveGameTo(good.toString()));
        byte[] bytes = Files.readAllBytes(good);
        Path truncated = Files.write(dir.resolve("bad"), Arrays.copyOf(bytes, bytes.length - 1));

        inventory.put(resource, 10L);
        health.health = 20;
        entities.createEnemyEntity();
        int sequence = entities.sequence();
        assertFalse(system.recover(truncated.toString()));
        assertSame(entity, engine.getEntities().first());
        assertEquals(sequence, entities.sequence());
        assertEquals(10L, inventory.get(resource));

        assertTrue(system.recover(good.toString()));
        assertEquals(1, engine.getEntities().size());
        assertEquals(80, HealthComponent.mapper.get(engine.getEntities().first()).health);
        assertEquals(123L, inventory.get(resource));
    }

    @Test
    void emissionWaveStateSurvivesSaveAndRecover(@TempDir Path dir) {
        var engine = new Engine();
        var inventory = new HashMap<ResourceType, Long>();
        var entities = new EntityFactory();
        var map = new MapSystem();
        var storage = new CloudStorageSystem(entities, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return inventory; }
        };
        var context = new LogicContextSystem();
        var enemies = new EnemySystem(entities, map, context);
        engine.addSystem(map);
        engine.addSystem(context);
        engine.addSystem(enemies);
        var system = new SerializationSystem(entities, new TokenTable(), new NotificationDisplay(),
                new Kryo(new com.esotericsoftware.kryo.util.MapReferenceResolver()), map, storage);
        engine.addSystem(system);

        enemies.restore(new EnemySystem.WaveState(170f, 3, 2));
        var file = dir.resolve("waves").toString();
        assertTrue(system.saveGameTo(file));

        enemies.initialize(99);
        assertEquals(EnemySystem.INITIAL_EMISSION_LIMIT, enemies.emissionLimit());
        assertEquals(0, enemies.waveNumber());
        assertEquals(0, enemies.pendingBursts());

        assertTrue(system.recover(file));
        assertEquals(170f, enemies.emissionLimit());
        assertEquals(3, enemies.waveNumber());
        assertEquals(2, enemies.pendingBursts());
    }

    @Test
    void burnedLogEventsSurviveSaveAndRecover(@TempDir Path dir) {
        var engine = new Engine();
        var inventory = new HashMap<ResourceType, Long>();
        var entities = new EntityFactory();
        var map = new MapSystem();
        var storage = new CloudStorageSystem(entities, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return inventory; }
        };
        engine.addSystem(map);
        var system = new SerializationSystem(entities, new TokenTable(), new NotificationDisplay(),
                new Kryo(new com.esotericsoftware.kryo.util.MapReferenceResolver()), map, storage);
        engine.addSystem(system);

        var entity = entities.createPlayerEntity(Flags.SERIALIZABLE);
        LogComponent.mapper.get(entity).add(new GameEvent.Burned(ResourceType.EXECUTABLE_CODE, 42, entity));
        engine.addEntity(entity);

        var file = dir.resolve("burned").toString();
        assertTrue(system.saveGameTo(file));
        assertTrue(system.recover(file));
        assertEquals(1, engine.getEntities().size());
        var entries = LogComponent.mapper.get(engine.getEntities().first()).entries();
        assertEquals(1, entries.size());
        var restored = assertInstanceOf(GameEvent.Burned.class, entries.getFirst());
        assertEquals(ResourceType.EXECUTABLE_CODE, restored.resource());
        assertEquals(42L, restored.amount());
    }
}
