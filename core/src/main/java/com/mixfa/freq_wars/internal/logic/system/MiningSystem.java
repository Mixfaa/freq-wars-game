package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.logic.model.StructurePrice;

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
        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        var worldStatus = worldSystem.getStatus(x, y);
        if (!worldStatus.entityClean() || worldStatus.mapClean())
            throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");

        var resourceType = ResourceType.fromOreType(worldStatus.mapType());
        if (resourceType == null)
            throw new GameException("Cannot deploy miner on tile without ore");


        var entity = engine.createEntity();
        entity.add(new MinerComponent(resourceType));
        var inventoryComp = entity.addAndReturn(inventorySystem.createComponent(entity));
        entity.add(new TileComponent(x, y));
        entity.add(atlasManagerSystem.createComponentFor(AtlasManagerSystem.Texture.MINER));
        var structure = minerCreator.create(inventoryComp.inventory);
        entity.add(structureSystem.createComponent(structure));

        engine.addEntity(entity);

        return structure;
    }

    public void upgradeMiner(Structure structure, MinerLevel level) {
        var entity = structureSystem.findEntity(structure);
        upgradeMiner(entity, level);
    }

    public void upgradeMiner(int x, int y, MinerLevel level) {
        var entity = structureSystem.findEntity(x, y);
        upgradeMiner(entity, level);
    }

    public void upgradeMiner(Entity entity, MinerLevel level) {
        if (entity == null)
            throw new GameException("Miner not found");

        var minerComp = MinerComponent.mapper.get(entity);
        if (minerComp == null)
            throw new GameException("Miner not found");

        if (minerComp.level.ordinal() >= level.ordinal())
            return;

        cloudStorageSystem.tryPayFor(StructurePrice.MINER_UPGRADE);
        minerComp.level = level;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var minerComp = MinerComponent.mapper.get(entity);
        var cycels = minerComp.timer.update(deltaTime);

        if (cycels != 0) {
            var oreAmount = (cycels * minerComp.level.extractionRate);
            inventorySystem.putUnsafe(minerComp.resourceType, oreAmount, entity);
        }
    }


}
