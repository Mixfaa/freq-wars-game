package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialIndex;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class DamageSystem extends LogicEntitySystem {
    private final Family family = Family.all(PositionComponent.class).one(HealthComponent.class, DamageComponent.class).get();

    private final List<Entity> enemyAttackers = new ArrayList<>();
    private final List<Entity> playerAttackers = new ArrayList<>();

    private final WorldSpatialIndex spatial;
    private final SpatialQuery candidates = new SpatialQuery();

    public DamageSystem(WorldSpatialIndex spatial) {
        this.spatial = spatial;
    }

    private void castDamage(
            List<Entity> src,
            SpatialIndex dst,
            float deltaTime
    ) {
        for (Entity ent : src) {
            var damageCmp = DamageComponent.mapper.get(ent);

            var healthCmp = HealthComponent.mapper.get(ent);
            if (healthCmp != null && !healthCmp.isWorking())
                continue;

            if (!Utils.isControlUnitEnabled(ent))
                continue;

            var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(ent);
            var posCmp = PositionComponent.mapper.get(ent);
            boolean consumed = resourceConsumerCmp == null;

            for (Entity target : dst.query(posCmp.x, posCmp.y, damageCmp.maxRadius, false, candidates)) {
                var targetPosCmp = PositionComponent.mapper.get(target);
                var distance = Utils.distance(posCmp, targetPosCmp);

                if (!damageCmp.damagePredicate.shouldDamage(ent, target, distance)) continue;

                if (!consumed) {
                    if (!resourceConsumerCmp.tryConsumeResources()) break;
                    consumed = true;
                }

                var targetHealthCmp = HealthComponent.mapper.get(target);
                var dmg = damageCmp.calculateDamage(distance, deltaTime);
                targetHealthCmp.receiveDamage(dmg);
            }
        }
    }

    @Override
    public void processLogic(float deltaTime) {
        enemyAttackers.clear();
        playerAttackers.clear();
        var entities = getEngine().getEntitiesFor(family);

        for (Entity entity : entities) {
            if (!Flags.isPlayerOrEnemy(entity)) continue;

            var isEnemy = Flags.isEnemy(entity);

            if (DamageComponent.mapper.has(entity))
                (isEnemy ? enemyAttackers : playerAttackers).add(entity);
        }

        if (enemyAttackers.isEmpty() && playerAttackers.isEmpty()) return;
        spatial.refreshTargets();
        castDamage(enemyAttackers, spatial.players, deltaTime);
        castDamage(playerAttackers, spatial.enemies, deltaTime);
    }
}
