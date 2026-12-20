package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.EntitySystem;

public abstract class LogicEntitySystem extends EntitySystem {
    @Override
    public final void update(float deltaTime) {
        processLogic(deltaTime);
    }

    public void processLogic(float deltaTime) {
    }
}
