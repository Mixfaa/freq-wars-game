package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.badlogic.ashley.core.Entity;

/** Entity IDs belong to one simulation and are restored with its save. */
public final class EntityFactory {
    private int sequence = 1;

    public int sequence() {
        return sequence;
    }

    public void recover(int sequence) {
        this.sequence = sequence;
    }

    private Entity create(int flags) {
        var entity = new Entity().add(new LogComponent());
        entity.flags = Flags.setId(flags, ++sequence);
        return entity;
    }

    public Entity createPlayerEntity(int flags) {
        return create(flags | Flags.PLAYER_ENTITY);
    }

    public Entity createEnemyEntity() {
        return create(Flags.ENEMY_ENTITY);
    }
}
