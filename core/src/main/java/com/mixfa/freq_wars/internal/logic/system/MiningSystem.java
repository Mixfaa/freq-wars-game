package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.Miner;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.component.*;
import com.mixfa.freq_wars.internal.logic.model.Costs;

public class MiningSystem extends IteratingSystem {
    private final CloudStorageSystem cloudStorageSystem;
    private final InventorySystem inventorySystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private static final Family family = Family.all(MinerComponent.class, TransformComponent.class, InventoryComponent.class).get();

    public MiningSystem(CloudStorageSystem cloudStorageSystem, AtlasManagerSystem atlasManagerSystem, InventorySystem inventorySystem) {
        super(family);
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.inventorySystem = inventorySystem;
    }

    public boolean deployMiner(int x, int y, Miner miner) {
        var engine = getEngine();
        var worldMap = WorldMapComponent.mapper.get(engine.getEntitiesFor(WorldMapComponent.family).first());
        var type = worldMap.worldMap[x][y];

        var oreType = switch (type) {
            case ORE_ALPHA -> ResourceType.ORE_ALPHA;
            case ORE_BETA -> ResourceType.ORE_BETA;
            case ORE_GAMMA -> ResourceType.ORE_GAMMA;
            default -> null;
        };
        if (oreType == null) return false;
        if (!cloudStorageSystem.tryPayFor(Costs.MINER.getCosts())) return false;

        var minerEntity = engine.createEntity();
        minerEntity.add(new MinerComponent(50, oreType, miner));
        minerEntity.add(new InventoryComponent());
        minerEntity.add(new TransformComponent(x, y));
        minerEntity.add(new TextureComponent(atlasManagerSystem.findRegion("drill")));

        engine.addEntity(minerEntity);

        return true;
    }

    public Entity findEntityForMiner(Miner miner) {
        var engine = getEngine();

        var entities = engine.getEntitiesFor(family);
        for (Entity entity : entities) {
            var minerComp = MinerComponent.mapper.get(entity);
            if (minerComp.miner == miner) return entity;
        }

        return null;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var minerComp = MinerComponent.mapper.get(entity);
        minerComp.stateTime += deltaTime;

        if (minerComp.stateTime >= 1.0f) {
            var times = (int) (minerComp.stateTime);
            minerComp.stateTime = minerComp.stateTime % 1.0f;

            var oreAmount = (times * minerComp.extractionRate);
            inventorySystem.putUnsafe(minerComp.resourceType, oreAmount, entity);

//                minerComp.miner.onResourceExtracted(
//                        Pools.oreTokenHandlePool().obtain().setup(minerComp.inventory, minerComp.resourceType, inventoryComp.inventoryId)
//                );


        }
    }
}
