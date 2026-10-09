package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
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
    private final CloudStorageSystem cloudStorageSystem;

    public ResourceProcessingSystem(StructureSystem structureSystem, StructureUpdateSystem structureUpdate, CloudStorageSystem cloudStorageSystem) {
        super(Family.all(
                ResourceProcessorComponent.class,
                HealthComponent.class,
                StructureComponent.class,
                PositionComponent.class).get());
        this.structureSystem = structureSystem;
        this.cloudStorageSystem = cloudStorageSystem;

        structureUpdate.registerUpdater(new StructureUpdaterData(
                ResourceProcessorComponent.mapper::has,
                this::upgradeProcessor,
                StructurePrice.PROCESSOR_UPGRADE
        ));
    }

    public void installModule(ResourceProcessorComponent resourceProcessorComp, ProcessingModule module) {
        if (resourceProcessorComp.processingModule == module) return;

        cloudStorageSystem.tryPayFor(StructurePrice.INSTALL_MODULE);
        resourceProcessorComp.processingModule = module;
        resourceProcessorComp.setResourceConversion(null);
    }

    public void installModule(Entity entity, ProcessingModule module) {
        var resourceProcessorComp = entity.getComponent(ResourceProcessorComponent.class);

        if (resourceProcessorComp.processingModule == module) return;

        cloudStorageSystem.tryPayFor(StructurePrice.INSTALL_MODULE);
        resourceProcessorComp.processingModule = module;
        resourceProcessorComp.setResourceConversion(null);
    }

    private void upgradeProcessor(Entity entity) {
        var resourceProcessorComp = ResourceProcessorComponent.mapper.get(entity);
        var nextLevel = resourceProcessorComp.level().nextLevel();

        if (resourceProcessorComp.level() == nextLevel)
            throw new GameException("Resource processor reached max level");
        resourceProcessorComp.setLevel(nextLevel);
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var resourceProcComp = ResourceProcessorComponent.mapper.get(entity);

        if (!resourceProcComp.resourceProcessingUnit.isEnabled()) return;
        if (resourceProcComp.resourceConvertion() == null) {
            resourceProcComp.timer.reset();
            return;
        }

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking()) {
            resourceProcComp.timer.reset();
            return;
        }

        if (resourceProcComp.timer.update()) {
            for (Map.Entry<ResourceType, Long> entry : resourceProcComp.conversionOutputs.entrySet()) {
                var type = entry.getKey();
                var amount = entry.getValue();
                structureSystem.putUnsafe(type, amount, entity);
            }
        }

        if (!resourceProcComp.timer.isActive()) {
            if (!structureSystem.tryTakeMulti(resourceProcComp.conversionInputs, entity)) {
                resourceProcComp.timer.reset();
                return;
            }

            resourceProcComp.timer.start();
        }
    }
}