package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.carrotsearch.hppc.IntArrayList;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;

import java.util.List;

public final class SerializationSupport {
    private SerializationSupport() {
    }

    private Engine engine;
    public static final SerializationSupport instance = new SerializationSupport();

    public void init(Engine engine) {
        this.engine = engine;
    }

    public AtlasManagerSystem atlasManagerSystem() {
        return engine.getSystem(AtlasManagerSystem.class);
    }

    public <T extends EntitySystem> T getSystem(Class<T> systemType) {
        return engine.getSystem(systemType);
    }

    public Entity findById(int id) {
        for (Entity entity : engine.getEntities())
            if (Flags.extractId(entity.flags) == id) return entity;
        return null;
    }
}
