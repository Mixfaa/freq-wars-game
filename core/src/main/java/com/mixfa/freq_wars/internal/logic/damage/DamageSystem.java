package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.damage.component.JammerControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.frequency.FrequencyOverlap;
import com.mixfa.freq_wars.internal.logic.frequency.FrequencyOverlapSystem;
import com.mixfa.freq_wars.internal.logic.frequency.component.FrequencyOverlapComponent;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventoryImpl;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class DamageSystem extends LogicEntitySystem {
    private final FrequencyOverlapSystem overlapSystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;
    private final InventorySystem inventorySystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final Family damagersFamily = Family.all(DamageComponent.class, PositionComponent.class).get();

    private float x = 0;
    private final float PERIOD = (float) (2 * Math.PI);

    public DamageSystem(FrequencyOverlapSystem overlapSystem, CloudStorageSystem cloudStorageSystem, MapSystem mapSystem, InventorySystem inventorySystem, AtlasManagerSystem atlasManagerSystem) {
        this.overlapSystem = overlapSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.mapSystem = mapSystem;
        this.inventorySystem = inventorySystem;
        this.atlasManagerSystem = atlasManagerSystem;
    }

    private boolean isOverlapping(float x, List<FrequencyOverlap> overlaps) {
        for (FrequencyOverlap overlap : overlaps)
            if (overlap.isOverlapping(x))
                return true;
        return false;
    }

    public <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        Utils.checkPos(x, y);
        mapSystem.getWorldMap()[x][y].checkCanPlaceStructure();

        cloudStorageSystem.tryPayFor(StructurePrice.JAMMER);

        var ent = EntityFactory.createPlayerEntity();
        var damageCmp = DamageComponent.jammer();
        ent.add(NameComponent.fakeJammerName());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.JAMMER));
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(damageCmp);
        ent.add(new RadiusComponent(() -> damageCmp.maxRadius));

        var jammerController = new JammerControlUnitImpl(ent, damageCmp, this);
        var inventory = new InventoryImpl(ent, inventorySystem);
        var impl = creator.create(inventory, jammerController);

        var inventoryCmp = inventorySystem.createComponent(
                ent,
                impl,
                inventory,
                StructureType.DEFENCE
        );
        ent.add(inventoryCmp);

        getEngine().addEntity(ent);

        return impl;
    }

    @Override
    public void processLogic(float deltaTime) {
        x += deltaTime;
        if (x > PERIOD)
            x -= PERIOD;

        var damagers = getEngine().getEntitiesFor(damagersFamily);
        for (Entity damager : damagers) {
            var healthCmp = HealthComponent.mapper.get(damager);
            if (healthCmp == null || !healthCmp.isWorking())
                continue;

            if (StructureComponent.mapper.has(damager) && !inventorySystem.tryTake(ResourceType.METADATA, 1, damager))
                continue;

            var overlapsComp = FrequencyOverlapComponent.mapper.get(damager);
            if (overlapsComp == null) {
                log.error("Cannot find overlaps for damager {}", damager);
                continue;
            }
            var damagerPositionComp = PositionComponent.mapper.get(damager);
            var damageComponent = DamageComponent.mapper.get(damager);

            for (Map.Entry<Entity, List<FrequencyOverlap>> entityListEntry : overlapsComp.damaingOverlaps.entrySet()) {
                var damagableEnt = entityListEntry.getKey();
                var overlaps = entityListEntry.getValue();

                var overlapping = isOverlapping(x, overlaps);
                if (!overlapping)
                    continue;

                var damagablePositionComp = PositionComponent.mapper.get(damagableEnt);
                var distance = Utils.distance(damagerPositionComp.x, damagerPositionComp.y, damagablePositionComp.x,
                        damagablePositionComp.y);

                var dmg = damageComponent.calculateDamage(distance, deltaTime);
                if (dmg > 0) {
                    var healthComp = HealthComponent.mapper.get(damagableEnt);
                    if (healthComp == null)
                        continue;
                    healthComp.receiveDamage(dmg);
                }
            }
        }
    }

    public void updateFrequency(Entity entity, FrequencyFunction frequencyFunction) {
        DamageComponent damageComponent = DamageComponent.mapper.get(entity);
        if (damageComponent == null) return;

        damageComponent.damageFreqFunc = frequencyFunction;
        overlapSystem.recalculateFrequency(entity);
    }
}