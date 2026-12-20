package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.esotericsoftware.kryo.Kryo;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.JShellNameClassResolver;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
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
    void truncatedSavePreservesLiveStateAndAllowsRetry(@TempDir Path dir) throws Exception {
        var engine = new Engine();
        var inventory = new HashMap<ResourceType, Long>();
        var entities = new EntityFactory();
        var storage = new CloudStorageSystem(entities, null, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return inventory; }
        };
        var resolver = new JShellNameClassResolver(ClassLoader.getPlatformClassLoader(), Map.of());
        var system = new SerializationSystem(entities, new TokenTable(), new NotificationDisplay(), new Kryo(resolver, new com.esotericsoftware.kryo.util.MapReferenceResolver()), new MapSystem(), storage);
        engine.addSystem(system);
        var resource = ResourceType.values()[0];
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
}
