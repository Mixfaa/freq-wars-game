package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.HashSet;
import java.util.Set;

public class QolSystem extends LogicEntitySystem implements EntityListener {
    public QolSystem() {

    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(StructureComponent.class, ResourceConsumerComponent.class).get(), this);
    }

    @Override
    public void entityAdded(Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(entity);

        structCmp.structControl.data().add(new NetworkStructData.ResourceData("Resource Consumer data", new HashSet<>(resourceConsumerCmp.resources.keySet())));
    }

    @Override
    public void entityRemoved(Entity entity) {

    }
}