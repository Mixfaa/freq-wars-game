package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;

public abstract class LogicIteratingSystem extends IteratingSystem {
    public LogicIteratingSystem(Family family) {
        super(family);
    }

    public LogicIteratingSystem(Family family, int priority) {
        super(family, priority);
    }

    @Override
    @Deprecated
    public void update(float deltaTime) {
        if (!LogicUpdateSupport.updateLogic) return;
        processLogic(LogicUpdateSupport.logicDeltaTime);
        super.update(LogicUpdateSupport.logicDeltaTime);
    }

    public void processLogic(float deltaTime) {
    }
}
