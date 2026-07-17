package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.inventory.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

public class MiningSystem extends LogicIteratingSystem {
    private final CloudStorageSystem cloudStorageSystem;
    private final InventorySystem inventorySystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;

    public MiningSystem(CloudStorageSystem cloudStorageSystem, AtlasManagerSystem atlasManagerSystem,
                        InventorySystem inventorySystem, MapSystem mapSystem) {
        super(Family.all(MinerComponent.class, HealthComponent.class, PositionComponent.class, InventoryComponent.class)
                .get());
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.inventorySystem = inventorySystem;
        this.mapSystem = mapSystem;
    }

    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator) {
        var engine = getEngine();
        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        var worldStatus = mapSystem.getStatus(x, y);
        if (!worldStatus.entityClean() || worldStatus.mapClean())
            throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");

        var tile = worldStatus.mapTile();
        if (!(tile instanceof WorldMapTile.OreDeposit oreDeposit))
            throw new GameException("Cannot deploy miner on tile without ore");

        var entity = EntityFactory.createPlayerEntity();
        entity.add(new MinerComponent(oreDeposit));
        var inventoryComp = entity.addAndReturn(inventorySystem.createComponent(entity));
        entity.add(PositionComponent.tile(x, y, PositionType.DYNAMIC));
        entity.add(HealthComponent.forMiner());
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.MINER));
        var structure = minerCreator.create(inventoryComp.inventory);
        entity.add(new StructureComponent(structure, StructureType.MINER));

        engine.addEntity(entity);

        return structure;
    }

    public void upgradeMiner(Structure structure, MinerLevel level) {
        var entity = mapSystem.findEntity(structure);
        upgradeMiner(entity, level);
    }

    public void upgradeMiner(int x, int y, MinerLevel level) {
        var entity = mapSystem.findEntity(x, y);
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

        var process = minerComp.timer.update();
        if (!process) return;

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking())
            return;

        var oreAmount = (long) (minerComp.level.extractionRate * minerComp.oreDeposit.amountSpeedMultiplier);
        inventorySystem.putUnsafe(minerComp.oreDeposit.oreType, oreAmount, entity);
    }
}
