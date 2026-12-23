package com.mixfa.freq_wars.internal.logic.mining;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.carrotsearch.hppc.cursors.ObjectLongCursor;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdaterData;
import com.mixfa.freq_wars.internal.utils.Utils;

public class MiningSystem extends LogicIteratingSystem {
    private final StructureSystem structureSystem;

    public MiningSystem(StructureSystem structureSystem, StructureUpdateSystem structureUpdate) {
        super(Family.all(MinerComponent.class, HealthComponent.class, PositionComponent.class, StructureComponent.class)
                .get());
        this.structureSystem = structureSystem;
        structureUpdate.registerUpdater(new StructureUpdaterData(
                MinerComponent.mapper::has,
                this::upgradeMiner,
                StructurePrice.MINER_UPGRADE
        ));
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
    public void processEntityLogic(Entity entity, float deltaTime) {
        tempTokenTable.clear();

        var minerComp = MinerComponent.mapper.get(entity);

        if (!Utils.isControlUnitEnabled(entity)) return;

        var process = minerComp.timer.update();
        if (!process) return;

        var healthComp = HealthComponent.mapper.get(entity);
        if (!healthComp.isWorking())
            return;

        minerComp.production(getEngine(), entity, tempTokenTable);
        for (ObjectLongCursor<ResourceType> cursor : tempTokenTable)
            structureSystem.sendOrThrow(cursor.key, cursor.value, entity);
    }
}
