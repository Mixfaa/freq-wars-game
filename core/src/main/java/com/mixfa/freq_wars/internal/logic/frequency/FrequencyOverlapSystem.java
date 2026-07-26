package com.mixfa.freq_wars.internal.logic.frequency;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.frequency.component.FrequencyOverlapComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;

import java.util.ArrayList;
import java.util.List;

public class FrequencyOverlapSystem extends LogicEntitySystem implements EntityListener {
    private final Family damageFamily = Family.all(DamageComponent.class).get();
    private final Family healthFamily = Family.all(HealthComponent.class).get();

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.one(DamageComponent.class, HealingComponent.class).get(), this);
    }

    private List<FrequencyOverlap> getDamageFreqOverlaps(
            Entity damager,
            Entity damageReceiver
    ) {
        if (Flags.isEnemy(damager) == Flags.isEnemy(damageReceiver)) return List.of();

        var dmgComp = DamageComponent.mapper.get(damager);
        if (dmgComp == null)
            return List.of();

        var healthComp = HealthComponent.mapper.get(damageReceiver);
        if (healthComp == null)
            return List.of();

        final var PERIOD = 2 * Math.PI;

        var overlaps = new ArrayList<FrequencyOverlap>();
        var xStart = -1f;
        var overlaping = false;
        for (float x = 0; x <= PERIOD; x += 0.001f) {
            var dmgFreq = dmgComp.damageFreqFunc.frequency(x);
            var healthFreq = healthComp.healthFreqFunc.frequency(x);

            if (Math.abs(dmgFreq - healthFreq) <= 0.1f) {
                overlaping = true;
                if (xStart < 0)
                    xStart = x;
            } else if (overlaping) {
                overlaps.add(new FrequencyOverlap(xStart, x));
                overlaping = false;
                xStart = -1f;
            }
        }

        return overlaps;
    }

    public void recalculateFrequency(Entity entity) {
        entityRemoved(entity);
        entityAdded(entity);
    }

    @Override
    public void entityAdded(Entity entity) {
        if (!Flags.isPlayerOrEnemy(entity)) return;

        var isEnemy = Flags.isEnemy(entity);

        var hasDmgComp = DamageComponent.mapper.has(entity);
        var hasHealthComp = HealthComponent.mapper.has(entity);

        if (hasDmgComp) {
            var overlapsComp = new FrequencyOverlapComponent();

            var damagableEntities = getEngine().getEntitiesFor(healthFamily);
            for (Entity ent : damagableEntities) {
                if (!Flags.isPlayerOrEnemy(ent)) continue;

                var overlaps = getDamageFreqOverlaps(entity, ent);
                if (overlaps.isEmpty()) continue;
                overlapsComp.damaingOverlaps.put(ent, overlaps);
            }
            entity.add(overlapsComp);
        }

        if (hasHealthComp) {
            var damagingEntities = getEngine().getEntitiesFor(damageFamily);
            for (Entity ent : damagingEntities) {
                if (!Flags.isPlayerOrEnemy(ent)) continue;
                if (Flags.isEnemy(ent) == isEnemy) continue;

                var overlapsComp = FrequencyOverlapComponent.mapper.get(ent);
                if (overlapsComp == null) throw new RuntimeException("Cannot find overlaps for " + ent);

                var newOverlaps = getDamageFreqOverlaps(ent, entity);
                if (newOverlaps.isEmpty()) continue;

                overlapsComp.damaingOverlaps.put(entity, newOverlaps);
            }
        }
    }

    @Override
    public void entityRemoved(Entity entity) {
        var damagers = getEngine().getEntitiesFor(damageFamily);
        for (Entity ent : damagers) {
            var overlapsComp = FrequencyOverlapComponent.mapper.get(ent);
            if (overlapsComp == null) continue;

            overlapsComp.damaingOverlaps.remove(ent);
        }
    }
}