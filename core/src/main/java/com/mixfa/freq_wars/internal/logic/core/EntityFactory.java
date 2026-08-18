package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;

public abstract class EntityFactory {
    abstract Entity createEntity(int flags);

    Entity createEntity() {
        return createEntity(0);
    }
}