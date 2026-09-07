package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.mixfa.freq_wars.api.model.TickClock;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogicContextSystem extends LogicEntitySystem implements EntityListener {
    private final UpdatableLogicContext logicContext = new UpdatableLogicContext();

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(this);
        super.addedToEngine(engine);
    }

    @Override
    public void entityAdded(Entity entity) {
        logicContext.onStructureAdded(entity);
    }

    @Override
    public void entityRemoved(Entity entity) {
        logicContext.onStructureRemoved(entity);
    }

    public LogicContext getLogicContext() {
        return logicContext;
    }
}