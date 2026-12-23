package com.mixfa.freq_wars.internal.logic.weapon;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.weapon.component.WeaponComponent;
import com.mixfa.freq_wars.internal.utils.Utils;


public class WeaponSystem extends IteratingSystem {
    private final GameEvents events;
    private final PlayerSystem playerSystem;
    private final SpatialQuery spatialQuery = new SpatialQuery();
    private final WorldSpatialIndex spatial;

    public WeaponSystem(GameEvents events, PlayerSystem playerSystem, WorldSpatialIndex spatial) {
        super(Family.all(WeaponComponent.class).get());
        this.events = events;
        this.playerSystem = playerSystem;
        this.spatial = spatial;

        events.subscribe(GameEvent.Attack.class, this::onAttack);
    }

    public void onAttack(GameEvent event) {
        var player = playerSystem.getPlayer();
        var posCmp = PositionComponent.mapper.get(player);
        var weaponCmp = WeaponComponent.mapper.get(player);

        if (weaponCmp.remainingCooldown > 0f) {
            return;
        }

        spatial.refreshTargets();
        for (Entity entity : spatial.enemies.query(posCmp.x, posCmp.y, weaponCmp.weapon.weaponStat.range(), false, spatialQuery)) {
            var enemyPosCmp = PositionComponent.mapper.get(entity);
            var healthCmp = HealthComponent.mapper.get(entity);
            var distance = Utils.distance(posCmp, enemyPosCmp);

            if (distance > weaponCmp.weapon.weaponStat.range()) continue;
            healthCmp.receiveDamage(weaponCmp.weapon.weaponStat.damage());
        }

        weaponCmp.remainingCooldown = weaponCmp.weapon.cooldownSeconds();
        events.publish(new GameEvent.WeaponUsed(player, weaponCmp.weapon));
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var weaponCmp = WeaponComponent.mapper.get(entity);
        weaponCmp.remainingCooldown = Math.max(weaponCmp.remainingCooldown - deltaTime, 0f);
    }
}
