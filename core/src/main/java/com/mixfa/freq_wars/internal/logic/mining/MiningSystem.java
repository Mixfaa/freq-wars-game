package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.MinerLevel;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public class MiningSystem extends LogicIteratingSystem {
    private final CloudStorageSystem cloudStorageSystem;
    private final StructureSystem structureSystem;
    private final MapSystem mapSystem;

    public MiningSystem(CloudStorageSystem cloudStorageSystem,
                        StructureSystem structureSystem, MapSystem mapSystem) {
        super(Family.all(MinerComponent.class, HealthComponent.class, PositionComponent.class, StructureComponent.class)
                .get());
        this.cloudStorageSystem = cloudStorageSystem;
        this.structureSystem = structureSystem;
        this.mapSystem = mapSystem;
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
        structureSystem.putUnsafe(minerComp.oreDeposit.oreType, oreAmount, entity);
    }
}