package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdaterData;
import com.mixfa.freq_wars.internal.utils.Utils;

public class MinerSystem extends LogicIteratingSystem {
    private final StructureSystem structureSystem;

    public MinerSystem(StructureSystem structureSystem, StructureUpdateSystem structureUpdate) {
        super(Family.all(MinerComponent.class, HealthComponent.class, PositionComponent.class, StructureComponent.class)
                .get());
        this.structureSystem = structureSystem;

        structureUpdate.registerUpdater(
                new StructureUpdaterData(
                        MinerComponent.mapper::has,
                        this::upgradeMiner,
                        StructurePrice.MINER_UPGRADE
                )
        );
    }

    private void upgradeMiner(Entity entity) {
        var minerComp = MinerComponent.mapper.get(entity);

        var nextLevel = minerComp.level.nextLevel();
        if (minerComp.level == nextLevel)
            throw new GameException("Miner reached max level");

        minerComp.level = nextLevel;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var minerComp = MinerComponent.mapper.get(entity);

        var process = minerComp.timer.update();
        if (!process) return;

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking())
            return;

        for (MinerComponent.DepositData deposit : minerComp.deposits) {
            var amountSpeedMultiplier = deposit.amountSpeedMultipler();
            var oreType = deposit.type();

            var oreAmount = (long) ((minerComp.level.extractionRate * amountSpeedMultiplier));
            if (amountSpeedMultiplier < 1 && Utils.random.nextBoolean()) {
                var infectedAmount = (long) (oreAmount * Utils.random.nextFloat(0f, 0.2f));
                structureSystem.putUnsafe(oreType, oreAmount - infectedAmount, entity);
                structureSystem.putUnsafe(oreType.infected(), infectedAmount, entity);
            } else
                structureSystem.putUnsafe(oreType, oreAmount, entity);
        }
    }
}