package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.carrotsearch.hppc.cursors.ObjectLongCursor;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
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

    private final ObjectLongHashMap<ResourceType> tempTokenTable = new ObjectLongHashMap<>();

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var minerComp = MinerComponent.mapper.get(entity);

        var process = minerComp.timer.update();
        if (!process) return;

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking())
            return;

        tempTokenTable.clear();

        for (MinerComponent.DepositData deposit : minerComp.deposits) {
            var amountSpeedMultiplier = deposit.amountSpeedMultipler();
            var oreType = deposit.type();

            var oreAmount = (long) ((minerComp.level.extractionRate * amountSpeedMultiplier));
            if (amountSpeedMultiplier < 1 && Utils.random.nextBoolean()) {
                var infectedAmount = (long) (oreAmount * Utils.random.nextFloat(0f, 0.2f));
                tempTokenTable.addTo(oreType, oreAmount - infectedAmount);
                tempTokenTable.addTo(oreType.infected(), infectedAmount);
            } else
                tempTokenTable.addTo(oreType, oreAmount);
            for (ObjectLongCursor<ResourceType> cursor : tempTokenTable)
                structureSystem.putUnsafe(cursor.key, cursor.value, entity);
        }
    }
}