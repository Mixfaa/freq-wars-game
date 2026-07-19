package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Map;

public class ResourceProcessingSystem extends LogicIteratingSystem {
    private final StructureSystem structureSystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;

    public ResourceProcessingSystem(StructureSystem structureSystem, CloudStorageSystem cloudStorageSystem, MapSystem mapSystem) {
        super(Family.all(ResourceProcessorComponent.class, HealthComponent.class, StructureComponent.class,
                PositionComponent.class).get());
        this.structureSystem = structureSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.mapSystem = mapSystem;
    }

    public void setConvertion(Entity entity, ResourceConvertion convertion) {
        ResourceProcessorComponent.mapper.get(entity).setResourceConvertion(convertion);
    }

    public ResourceConvertion getConvertion(Entity entity) {
        return ResourceProcessorComponent.mapper.get(entity).resourceConvertion();
    }

    public void upgradeProcessor(Structure structure, ProcessorLevel level) {
        var entity = mapSystem.findEntity(structure);
        upgradeProcessor(entity, level);
    }

    public void upgradeProcessor(int x, int y, ProcessorLevel level) {
        var entity = mapSystem.findEntity(x, y);
        upgradeProcessor(entity, level);
    }

    public void upgradeProcessor(Entity entity, ProcessorLevel level) {
        if (entity == null)
            throw new GameException("Processor not found");

        var resourceProcessorComp = ResourceProcessorComponent.mapper.get(entity);
        if (resourceProcessorComp == null)
            throw new GameException("Processor not found");

        if (resourceProcessorComp.level().ordinal() >= level.ordinal())
            return;

        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR_UPGRADE);
        resourceProcessorComp.setLevel(level);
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