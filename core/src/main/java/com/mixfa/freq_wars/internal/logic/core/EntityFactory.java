package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;
import com.carrotsearch.hppc.IntStack;

public final class EntityFactory {
    private static final IntStack freeIds = new IntStack();
    private static int idSequence = 1;

    private static int nextId() {
        return freeIds.isEmpty() ? ++idSequence : freeIds.pop();
    }

    public static Entity createEntity(int entityFlags) {
        var ent = new Entity();
        ent.flags = Flags.setId(entityFlags, nextId());
        return ent;
    }

    public static Entity createPlayerStructure() {
        return createEntity(Flags.PLAYER_ENTITY | Flags.SERIALIZABLE);
    }

    public static Entity createPlayerEntity(int flags) {
        return createEntity(Flags.setFlag(flags, Flags.PLAYER_ENTITY));
    }

    public static Entity createEnemyEntity() {
        return createEntity(Flags.ENEMY_ENTITY);
    }
}