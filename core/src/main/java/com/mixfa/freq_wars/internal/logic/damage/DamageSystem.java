package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.frequency.FrequencyOverlap;
import com.mixfa.freq_wars.internal.logic.frequency.FrequencyOverlapSystem;
import com.mixfa.freq_wars.internal.logic.frequency.component.FrequencyOverlapComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class DamageSystem extends LogicEntitySystem {
    private final FrequencyOverlapSystem overlapSystem;
    private final Family damagersFamily = Family.all(DamageComponent.class, PositionComponent.class).get();

    private float x = 0;
    private final float PERIOD = (float) (2 * Math.PI);

    public DamageSystem(FrequencyOverlapSystem overlapSystem) {
        this.overlapSystem = overlapSystem;
    }

    private boolean isOverlapping(float x, List<FrequencyOverlap> overlaps) {
        for (FrequencyOverlap overlap : overlaps)
            if (overlap.isOverlapping(x))
                return true;
        return false;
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

            var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(damager);
            if (resourceConsumerCmp != null && !resourceConsumerCmp.tryConsumeResources())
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