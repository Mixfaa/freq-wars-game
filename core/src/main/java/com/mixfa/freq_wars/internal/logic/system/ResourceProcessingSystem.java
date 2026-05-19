package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.logic.model.Costs;

public class ResourceProcessingSystem extends IteratingSystem {
    private final InventorySystem inventorySystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final StructureSystem structureSystem;
    private final WorldSystem worldSystem;

    public ResourceProcessingSystem(InventorySystem inventorySystem, CloudStorageSystem cloudStorageSystem, AtlasManagerSystem atlasManagerSystem, StructureSystem structureSystem, WorldSystem worldSystem) {
        super(Family.all(ResourceProcessorComponent.class, InventoryComponent.class).get());
        this.inventorySystem = inventorySystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.structureSystem = structureSystem;
        this.worldSystem = worldSystem;
    }

    public void setConvertion(Entity entity, ResourceConvertion convertion) {
        ResourceProcessorComponent.mapper.get(entity)
                .convertion = convertion;
    }

    public ResourceConvertion getConvertion(Entity entity) {
        return ResourceProcessorComponent.mapper.get(entity).convertion;
    }

    public <T extends Structure> T deployResourceProcesor(int x, int y, StructureCreators.Processor<T> creator) {
        if (!cloudStorageSystem.tryPayFor(Costs.PROCESSOR.getCosts()))
            throw new IllegalStateException("Not enough resources to deploy resource processor");

        if (!worldSystem.getStatus(x, y).fullyClean())
            throw new IllegalStateException("Cannot deploy resource processor on non-cleaned cell");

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

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var resourceProcComp = ResourceProcessorComponent.mapper.get(entity);
        if (resourceProcComp.convertion == null) return;

        resourceProcComp.timer += deltaTime;
        if (resourceProcComp.timer >= resourceProcComp.convertion.time()) {
            resourceProcComp.timer = 0;

            if (inventorySystem.tryTakeUnsafe(resourceProcComp.convertion.input(), entity))
                inventorySystem.putUnsafe(resourceProcComp.convertion.output(), entity);
        }
    }
}