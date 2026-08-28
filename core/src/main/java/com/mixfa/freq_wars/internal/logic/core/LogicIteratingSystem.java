package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;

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

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        try {
            processEntityLogic(entity, deltaTime);
        } catch (Exception ex) {
            var logger = GameCtx.logger();
            if (logger instanceof WebSocketLoggerImpl webSocketLogger)
                webSocketLogger.logException(ex);
        }
    }

    public abstract void processEntityLogic(Entity entity, float deltaTime);

}