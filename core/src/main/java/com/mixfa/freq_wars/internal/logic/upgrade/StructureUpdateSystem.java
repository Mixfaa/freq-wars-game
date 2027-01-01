package com.mixfa.freq_wars.internal.logic.upgrade;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.ArrayList;
import java.util.List;

public class StructureUpdateSystem extends LogicEntitySystem {
    public static final float REPAIR_HP_PER_SCRAP = 100f;
    private static final Family REPAIRABLE_STRUCTURES = Family.all(StructureComponent.class, HealthComponent.class).get();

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

    public long repairCost(Entity ent) {
        if (ent == null || !StructureComponent.mapper.has(ent)) return 0L;
        var health = HealthComponent.mapper.get(ent);
        if (health == null || health.health >= health.maxHealth) return 0L;
        return Math.max(1L, (long) Math.ceil((health.maxHealth - health.health) / REPAIR_HP_PER_SCRAP));
    }

    public long repairStructure(Entity ent) {
        if (ent == null || !StructureComponent.mapper.has(ent))
            throw new GameException("Structure not found");
        var health = HealthComponent.mapper.get(ent);
        if (health == null || health.health >= health.maxHealth)
            throw new GameException("Structure is already at full health");

        long cost = repairCost(ent);
        if (!cloudStorageSystem.tryPay(ResourceType.HARDWARE_SCRAP, cost)) {
            long have = cloudStorageSystem.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L);
            throw new GameException("Not enough Hardware scrap in Evil (" + have + " / " + cost + ")");
        }
        health.health = health.maxHealth;
        return cost;
    }

    public long repairStructure(int x, int y) {
        return repairStructure(mapSystem.findEntity(x, y));
    }

    public int damagedStructureCount() {
        var engine = getEngine();
        if (engine == null) return 0;
        int count = 0;
        for (Entity entity : engine.getEntitiesFor(REPAIRABLE_STRUCTURES)) {
            if (Flags.hasFlag(entity.flags, Flags.PLAYER_ENTITY) && repairCost(entity) > 0) count++;
        }
        return count;
    }

    public long totalRepairCost() {
        var engine = getEngine();
        if (engine == null) return 0L;
        long total = 0L;
        for (Entity entity : engine.getEntitiesFor(REPAIRABLE_STRUCTURES)) {
            if (Flags.hasFlag(entity.flags, Flags.PLAYER_ENTITY)) total += repairCost(entity);
        }
        return total;
    }

    public int repairAllStructures() {
        var engine = getEngine();
        if (engine == null) return 0;
        var damaged = new ArrayList<Entity>();
        long totalCost = 0L;
        for (Entity entity : engine.getEntitiesFor(REPAIRABLE_STRUCTURES)) {
            if (!Flags.hasFlag(entity.flags, Flags.PLAYER_ENTITY)) continue;
            long cost = repairCost(entity);
            if (cost > 0) {
                damaged.add(entity);
                totalCost += cost;
            }
        }
        if (damaged.isEmpty()) return 0;
        if (!cloudStorageSystem.tryPay(ResourceType.HARDWARE_SCRAP, totalCost)) {
            long have = cloudStorageSystem.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L);
            throw new GameException("Not enough Hardware scrap in Evil (" + have + " / " + totalCost + ")");
        }
        for (Entity entity : damaged) {
            var health = HealthComponent.mapper.get(entity);
            health.health = health.maxHealth;
        }
        return damaged.size();
    }
}
