package com.mixfa.freq_wars.internal.logic.resource;

import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntityListener;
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

public class ResourceProcessingSystem extends LogicIteratingSystem implements EntityListener {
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

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        engine.addEntityListener(getFamily(), this);
        for (var entity : getEntities()) entityAdded(entity);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        engine.removeEntityListener(this);
        for (var entity : getEntities()) entityRemoved(entity);
        super.removedFromEngine(engine);
    }

    @Override
    public void entityAdded(Entity entity) {
        var processor = ResourceProcessorComponent.mapper.get(entity);
        processor.research = getEngine().getSystem(ResearchSystem.class);
        processor.installer = module -> installModule(entity, module);
        processor.bindRequests(StructureComponent.mapper.get(entity).structControl);
    }

    @Override
    public void entityRemoved(Entity entity) {
        var processor = ResourceProcessorComponent.mapper.get(entity);
        if (processor != null) {
            processor.research = null;
            processor.installer = null;
            processor.bindRequests(null);
        }
    }

    public void installModule(Entity entity, ProcessingModule module) {
        var resourceProcessorComp = entity.getComponent(ResourceProcessorComponent.class);

        if (resourceProcessorComp.processingModule == module) return;

        if (resourceProcessorComp.research != null) resourceProcessorComp.research.require(Technology.required(module));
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
        var recipe = resourceProcComp.resourceConversion();
        if (recipe == null) {
            resourceProcComp.timer.reset();
            return;
        }
        if (resourceProcComp.research != null && !resourceProcComp.research.unlocked(Technology.required(recipe))) return;

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking()) {
            resourceProcComp.timer.reset();
            return;
        }

        if (resourceProcComp.timer.update()) {
            for (Map.Entry<ResourceType, Long> entry : resourceProcComp.conversionOutputs.entrySet()) {
                var type = entry.getKey();
                var amount = entry.getValue();
                structureSystem.sendOrThrow(type, amount, entity);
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
