package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.carrotsearch.hppc.IntObjectHashMap;

public final class EntityLookup implements EntityListener {
    private EntityLookup() {
    }

    public static final EntityLookup instance = new EntityLookup();

    public void init(Engine engine) {
        engine.addEntityListener(instance);
    }

    private final IntObjectHashMap<Entity> table = new IntObjectHashMap<>();

    @Override
    public void entityAdded(Entity entity) {
        var id = Flags.extractId(entity.flags);
        if (id != 0)
            table.put(id, entity);
    }

    @Override
    public void entityRemoved(Entity entity) {
        var id = Flags.extractId(entity.flags);
        if (id != 0)
            table.remove(id);
    }

    public Entity get(int id) {
        return table.get(id);
    }
}
