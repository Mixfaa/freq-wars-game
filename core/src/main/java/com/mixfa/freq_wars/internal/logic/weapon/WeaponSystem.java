package com.mixfa.freq_wars.internal.logic.weapon;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.weapon.component.WeaponComponent;
import com.mixfa.freq_wars.internal.utils.Utils;


public class WeaponSystem extends EntitySystem {
    private final GameEvents events;
    private final PlayerSystem playerSystem;
    private final SpatialQuery spatialQuery = new SpatialQuery();
    private final WorldSpatialIndex spatial;
    private GameEvents.Subscription attackSubscription;

    public WeaponSystem(GameEvents events, PlayerSystem playerSystem, WorldSpatialIndex spatial) {
        setProcessing(false);
        this.events = events;
        this.playerSystem = playerSystem;
        this.spatial = spatial;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        attackSubscription = events.subscribe(GameEvent.AttackRequest.class, this::onAttack);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        if (attackSubscription != null) {
            attackSubscription.close();
            attackSubscription = null;
        }
        super.removedFromEngine(engine);
    }

    private void onAttack(GameEvent.AttackRequest attack) {
        var player = playerSystem.getPlayer();
        var posCmp = PositionComponent.mapper.get(player);
        var weaponCmp = WeaponComponent.mapper.get(player);

        if (weaponCmp.hasAttacked && attack.tick() - weaponCmp.lastAttackTick < weaponCmp.weapon.cooldownTicks()) {
            return;
        }

        spatial.refreshTargets();
        for (Entity entity : spatial.enemies.query(posCmp.x, posCmp.y, weaponCmp.weapon.weaponStat.range(), false, spatialQuery)) {
            var enemyPosCmp = PositionComponent.mapper.get(entity);
            var healthCmp = HealthComponent.mapper.get(entity);
            var distance = Utils.distance(posCmp, enemyPosCmp);

            if (distance > weaponCmp.weapon.weaponStat.range()) continue;
            float healthBefore = healthCmp.health;
            if (healthBefore <= 0) continue;
            float damage = Math.min(healthBefore, weaponCmp.weapon.weaponStat.damage());
            healthCmp.receiveDamage(weaponCmp.weapon.weaponStat.damage());
            events.publish(new GameEvent.WeaponHit(
                enemyPosCmp.x,
                enemyPosCmp.y + enemyPosCmp.height / 2 + 7,
                damage,
                healthCmp.health <= 0
            ));
        }

        weaponCmp.lastAttackTick = attack.tick();
        weaponCmp.hasAttacked = true;
        events.publish(new GameEvent.WeaponUsed(player, weaponCmp.weapon));
    }
}
