package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;


public class QolSystem extends LogicEntitySystem implements EntityListener {
    public QolSystem() {

    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(StructureComponent.class).get(), this);
        super.addedToEngine(engine);
    }

    @Override
    public void entityAdded(Entity entity) {
        if (Flags.hasFlag(entity.flags,  Flags.DESERIALIZATION))
            return;

        var structCmp = StructureComponent.mapper.get(entity);

        var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(entity);
        if (resourceConsumerCmp != null) {
            var inputs = new NetworkStructData.ResourceData("Requested supplies", resourceConsumerCmp.resources.keySet());
            structCmp.structControl.data().add(inputs);
            DefaultImpl.addSupplySettings(structCmp.structControl);
        }

        var controlUnitCmp = ControlUnitComponent.mapper.get(entity);
        if (controlUnitCmp != null)
            structCmp.structControl.data().add(controlUnitCmp.isEnabledData);
    }

    @Override
    public void entityRemoved(Entity entity) {

    }
}