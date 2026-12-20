package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;

import java.util.LinkedHashMap;

public final class SerializationSupport {

    private Engine engine;

    public void init(Engine engine) {
        this.engine = engine;
    }

    public AtlasManagerSystem atlasManagerSystem() {
        return engine.getSystem(AtlasManagerSystem.class);
    }

    public <T extends EntitySystem> T getSystem(Class<T> systemType) {
        return engine.getSystem(systemType);
    }

    private final LinkedHashMap<Integer, Entity> entities = new LinkedHashMap<>();

    void addEntity(Entity entity) {
        int id = Flags.extractId(entity.flags);
        if (entities.putIfAbsent(id, entity) != null)
            throw new IllegalArgumentException("Duplicate entity ID " + id);
    }

    void addEntitiesToEngine() {
        entities.values().forEach(engine::addEntity);
    }

    void clearPendingEntities() {
        entities.clear();
    }

    public Entity findById(int id) {
        var entity = entities.get(id);
        if (entity == null)
            throw new IllegalArgumentException("Unknown entity ID " + id);
        return entity;
    }
}
