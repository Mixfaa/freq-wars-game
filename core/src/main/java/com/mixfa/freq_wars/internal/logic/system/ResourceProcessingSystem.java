package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.logic.model.StructurePrice;

public class ResourceProcessingSystem extends IteratingSystem {
    private final InventorySystem inventorySystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final StructureSystem structureSystem;
    private final WorldSystem worldSystem;

    private final Family family = Family.all(ResourceProcessorComponent.class, TileComponent.class, StructureComponent.class).get();

    public ResourceProcessingSystem(InventorySystem inventorySystem, CloudStorageSystem cloudStorageSystem, AtlasManagerSystem atlasManagerSystem, StructureSystem structureSystem, WorldSystem worldSystem) {
        super(Family.all(ResourceProcessorComponent.class, InventoryComponent.class).get());
        this.inventorySystem = inventorySystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.structureSystem = structureSystem;
        this.worldSystem = worldSystem;
    }

    public void setConvertion(Entity entity, ResourceConvertion convertion) {
        ResourceProcessorComponent.mapper.get(entity).setResourceConvertion(convertion);

    }

    public ResourceConvertion getConvertion(Entity entity) {
        return ResourceProcessorComponent.mapper.get(entity).resourceConvertion();
    }

    public <T extends Structure> T deployResourceProcesor(int x, int y, StructureCreators.Processor<T> creator) {
        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR);

        if (!worldSystem.getStatus(x, y).fullyClean())
            throw new GameException("Cannot deploy resource processor on non-cleaned cell");

        var engine = getEngine();

        var entity = engine.createEntity();
        entity.add(new TileComponent(x, y));

        var inventComp = entity.addAndReturn(inventorySystem.createComponent(entity));
        var resourceProcessorComp = entity.addAndReturn(new ResourceProcessorComponent(entity, this));

        entity.add(atlasManagerSystem.createComponentFor(AtlasManagerSystem.Texture.PROCESSOR));

        var structure = creator.create(inventComp.inventory, resourceProcessorComp.resourceProcessingUnit);

        entity.add(structureSystem.createComponent(structure));

        engine.addEntity(entity);

        return structure;
    }

    public void upgradeProcessor(Structure structure, ProcessorLevel level) {
        var entity = structureSystem.findEntity(structure);
        upgradeProcessor(entity, level);
    }

    public void upgradeProcessor(int x, int y, ProcessorLevel level) {
        var entity = structureSystem.findEntity(x, y);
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
        if (resourceProcComp.resourceConvertion() == null) return;

        var cycles = resourceProcComp.timer.update(deltaTime);
        for (int i = 0; i < cycles; i++)
            if (inventorySystem.tryTakeUnsafe(resourceProcComp.inputs, entity))
                inventorySystem.putUnsafe(resourceProcComp.outputs, entity);
            else
                break;
    }
}