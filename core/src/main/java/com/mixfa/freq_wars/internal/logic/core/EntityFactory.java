package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;

public class EntityFactory {
    public static Entity createEntity(
            int entityFlags
    ) {
        var ent = new Entity();
        ent.flags = entityFlags;
        return ent;
    }

    public static Entity createPlayerEntity() {
        return createEntity(Flags.PLAYER_ENTIY);
    }

    public static Entity createPlayerEntity(int flags) {
        return createEntity(Flags.setFlag(flags, Flags.PLAYER_ENTIY));
    }

    public static Entity createEnemyEntity() {
        return createEntity(Flags.ENEMY_ENTITY);
    }

    public static Entity createEntity() {
        return createEntity(0);
    }
}
