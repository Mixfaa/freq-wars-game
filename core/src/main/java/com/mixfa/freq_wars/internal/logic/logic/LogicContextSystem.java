package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public class LogicContextSystem extends LogicEntitySystem implements EntityListener {
    private final UpdatableLogicContext logicContext = new UpdatableLogicContext();

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(StructureComponent.class, PositionComponent.class, HealthComponent.class).get(), this);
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