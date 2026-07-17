package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.EntitySystem;

public abstract class LogicEntitySystem extends EntitySystem {
    @Override
    @Deprecated
    public void update(float deltaTime) {
        if (!LogicUpdateSupport.updateLogic)
            return;
        processLogic(LogicUpdateSupport.logicDeltaTime);
    }

    public void processLogic(float deltaTime) {
    }
}
