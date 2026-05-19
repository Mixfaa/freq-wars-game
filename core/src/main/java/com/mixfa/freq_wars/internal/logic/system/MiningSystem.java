package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.MinerLevel;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.logic.model.Costs;

public class MiningSystem extends IteratingSystem {
    private final CloudStorageSystem cloudStorageSystem;
    private final InventorySystem inventorySystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final StructureSystem structureSystem;
    private final WorldSystem worldSystem;
    private static final Family family = Family.all(MinerComponent.class, TileComponent.class, InventoryComponent.class).get();

    public MiningSystem(CloudStorageSystem cloudStorageSystem, AtlasManagerSystem atlasManagerSystem, InventorySystem inventorySystem, StructureSystem structureSystem, WorldSystem worldSystem) {
        super(family);
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.inventorySystem = inventorySystem;
        this.structureSystem = structureSystem;
        this.worldSystem = worldSystem;
    }

    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator) {
        var engine = getEngine();

        var worldStatus = worldSystem.getStatus(x, y);
        if (!worldStatus.entityClean() || worldStatus.mapClean())
            throw new IllegalStateException("Cannot deploy miner on non-empty tile or tile without ore");

        var resourceType = ResourceType.fromOreType(worldStatus.mapType());
        if (resourceType == null)
            throw new IllegalStateException("Cannot deploy miner on tile without ore");

        if (!cloudStorageSystem.tryPayFor(Costs.MINER.getCosts()))
            throw new IllegalStateException("Not enough resources to deploy miner");

        var entity = engine.createEntity();
        entity.add(new MinerComponent(MinerLevel.LEVEL_1, resourceType));
        var inventoryComp = entity.addAndReturn(inventorySystem.createComponent(entity));
        entity.add(new TileComponent(x, y));
        entity.add(atlasManagerSystem.createComponentFor(AtlasManagerSystem.Texture.MINER));
        var structure = minerCreator.create(inventoryComp.inventory);
        entity.add(structureSystem.createComponent(structure));

        engine.addEntity(entity);

        return structure;
    }


    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var minerComp = MinerComponent.mapper.get(entity);
        minerComp.stateTime += deltaTime;

        if (minerComp.stateTime >= 1.0f) {
            var times = (int) (minerComp.stateTime);
            minerComp.stateTime = minerComp.stateTime % 1.0f;

            var oreAmount = (times * minerComp.level.extractionRate);
            inventorySystem.putUnsafe(minerComp.resourceType, oreAmount, entity);
        }
    }
}
