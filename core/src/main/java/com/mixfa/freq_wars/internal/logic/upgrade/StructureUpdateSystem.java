package com.mixfa.freq_wars.internal.logic.upgrade;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.ArrayList;
import java.util.List;

public class StructureUpdateSystem extends LogicEntitySystem {
    private final MapSystem mapSystem;
    private final CloudStorageSystem cloudStorageSystem;

    public StructureUpdateSystem(MapSystem mapSystem, CloudStorageSystem cloudStorageSystem) {
        this.mapSystem = mapSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        registerUpdater(
            new StructureUpdaterData(
                StructureComponent.mapper::has,
                this::upgradeStructure,
                StructurePrice.STRUCTURE_UPDATE
            )
        );
    }

    private void upgradeStructure(Entity ent) {
        var structCmp = StructureComponent.mapper.get(ent);
        var nextLevel = structCmp.level.nextLevel();
        if (structCmp.level == nextLevel)
            throw new GameException("Structure reached max level");
        structCmp.level = nextLevel;
    }

    public List<StructureUpdaterData> availableUpgrades(Entity entity) {
        if (entity == null) return List.of();
        return updaters.stream().filter(u -> u.filter().test(entity)).toList();
    }


    private final List<StructureUpdaterData> updaters = new ArrayList<>();

    public void registerUpdater(StructureUpdaterData updater) {
        updaters.add(updater);
    }

    public void upgradeStruct(Entity ent, StructurePrice preferableUpdate) {
        StructureUpdaterData updater = null;
        for (StructureUpdaterData updaterData : updaters)
            if (updaterData.filter().test(ent) && (preferableUpdate == null || preferableUpdate == updaterData.price())) {
                updater = updaterData;
                break;
            }

        if (updater == null) throw new GameException("Updater not found");

        if (!cloudStorageSystem.hasEnoughResources(updater.price()))
            throw new GameException("Not enough resources");
        updater.updater().accept(ent);
        cloudStorageSystem.tryPayFor(updater.price());
    }

    public void upgradeStruct(int x, int y) {
        upgradeStruct(x, y, null);
    }

    public void upgradeStruct(int x, int y, StructurePrice preferableUpdate) {
        var ent = mapSystem.findEntity(x, y);
        if (ent == null) throw new GameException("Structure not found");

        upgradeStruct(ent, preferableUpdate);
    }
}
