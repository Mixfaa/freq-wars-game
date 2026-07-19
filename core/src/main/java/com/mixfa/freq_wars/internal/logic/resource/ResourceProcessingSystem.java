package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventoryImpl;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Map;

public class ResourceProcessingSystem extends LogicIteratingSystem {
    private final InventorySystem inventorySystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;

    public ResourceProcessingSystem(InventorySystem inventorySystem, CloudStorageSystem cloudStorageSystem,
                                    AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem) {
        super(Family.all(ResourceProcessorComponent.class, HealthComponent.class, StructureComponent.class,
                PositionComponent.class).get());
        this.inventorySystem = inventorySystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
    }

    public void setConvertion(Entity entity, ResourceConvertion convertion) {
        ResourceProcessorComponent.mapper.get(entity).setResourceConvertion(convertion);
    }

    public ResourceConvertion getConvertion(Entity entity) {
        return ResourceProcessorComponent.mapper.get(entity).resourceConvertion();
    }

    public <T extends Structure> T deployResourceProcesor(int x, int y, StructureCreators.Processor<T> creator) {
        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR);

        if (!mapSystem.getStatus(x, y).fullyClean())
            throw new GameException("Cannot deploy resource processor on non-cleaned cell");

        var engine = getEngine();

        var entity = EntityFactory.createPlayerEntity();
        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
        entity.add(HealthComponent.forProcessor());
        entity.add(NameComponent.fakeProcessorName());

        var inventory = new InventoryImpl(entity, inventorySystem);
        var resourceProcessorComp = entity.addAndReturn(new ResourceProcessorComponent(entity, this));
        var impl = creator.create(inventory, resourceProcessorComp.resourceProcessingUnit);

        entity.addAndReturn(inventorySystem.createComponent(entity, impl, inventory, StructureType.PROCESSOR));

        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.PROCESSOR));

        engine.addEntity(entity);

        return impl;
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

        if (!inventorySystem.tryTakeUnsafe(resourceProcComp.conversionInputs, entity))
            return;

        for (Map.Entry<ResourceType, Long> entry : resourceProcComp.conversionOutputs.entrySet()) {
            var type = entry.getKey();
            var amount = entry.getValue();
            inventorySystem.putUnsafe(type, amount, entity);
        }
    }
}