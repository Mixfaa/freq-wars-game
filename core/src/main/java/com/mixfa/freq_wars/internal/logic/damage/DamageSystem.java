package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class DamageSystem extends LogicEntitySystem {
    private final Family family = Family.all(PositionComponent.class).one(HealingComponent.class, DamageComponent.class).get();

    private final List<Entity> enemies = new ArrayList<>();
    private final List<Entity> playerEntities = new ArrayList<>();

    private static void castDamage(
            List<Entity> src,
            List<Entity> dst,
            float deltaTime
    ) {
        for (Entity ent : src) {
            var damageCmp = DamageComponent.mapper.get(ent);
            if (damageCmp == null) continue;

            var healthCmp = HealthComponent.mapper.get(ent);
            if (healthCmp != null && !healthCmp.isWorking())
                continue;

            var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(ent);
            if (resourceConsumerCmp != null && !resourceConsumerCmp.tryConsumeResources())
                continue;

            var posCmp = PositionComponent.mapper.get(ent);

            for (Entity target : dst) {
                var targetHealthCmp = HealthComponent.mapper.get(target);
                if (targetHealthCmp == null) continue;

                var targetPosCmp = PositionComponent.mapper.get(target);
                var distance = Utils.distance(posCmp, targetPosCmp);

                if (!damageCmp.damagePredicate.shouldDamage(ent, target, distance)) continue;

                var dmg = damageCmp.calculateDamage(distance, deltaTime);
                targetHealthCmp.receiveDamage(dmg);
            }
        }
    }

    @Override
    public void processLogic(float deltaTime) {
        var entities = getEngine().getEntitiesFor(family);

        for (Entity entity : entities) {
            if (!Flags.isPlayerOrEnemy(entity)) continue;

            var isEnemy = Flags.isPlayerEntity(entity);

            if (isEnemy)
                enemies.add(entity);
            else
                playerEntities.add(entity);
        }

        castDamage(enemies, playerEntities, deltaTime);
        castDamage(playerEntities, enemies, deltaTime);

        enemies.clear();
        playerEntities.clear();
    }
}