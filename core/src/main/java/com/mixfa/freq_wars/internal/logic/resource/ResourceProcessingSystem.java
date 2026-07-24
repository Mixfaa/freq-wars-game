package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.api.model.StructurePrice;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdaterData;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Map;

public class ResourceProcessingSystem extends LogicIteratingSystem {
    private final StructureSystem structureSystem;

    public ResourceProcessingSystem(StructureSystem structureSystem, StructureUpdateSystem structureUpdate) {
        super(Family.all(ResourceProcessorComponent.class, HealthComponent.class, StructureComponent.class,
                PositionComponent.class).get());
        this.structureSystem = structureSystem;


        structureUpdate.registerUpdater(new StructureUpdaterData(
                ResourceProcessorComponent.mapper::has,
                this::upgradeProcessor,
                StructurePrice.PROCESSOR_UPGRADE
        ));

    }

    public void setConversion(Entity entity, ResourceConvertion conversion) {
        ResourceProcessorComponent.mapper.get(entity).setResourceConvertion(conversion);
    }

    public ResourceConvertion getConversion(Entity entity) {
        return ResourceProcessorComponent.mapper.get(entity).resourceConvertion();
    }

    public void upgradeProcessor(Entity entity) {
        var resourceProcessorComp = ResourceProcessorComponent.mapper.get(entity);
        resourceProcessorComp.setLevel(resourceProcessorComp.level().nextLevel());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var resourceProcComp = ResourceProcessorComponent.mapper.get(entity);
        if (resourceProcComp.timer.update())
            return;

        if (resourceProcComp.resourceConvertion() == null)
            return;
        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking())
            return;

        if (!structureSystem.tryTakeMulti(resourceProcComp.conversionInputs, entity))
            return;

        for (Map.Entry<ResourceType, Long> entry : resourceProcComp.conversionOutputs.entrySet()) {
            var type = entry.getKey();
            var amount = entry.getValue();
            structureSystem.putUnsafe(type, amount, entity);
        }
    }
}