package com.mixfa.freq_wars.internal.logic.player;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.VelocityComponent;
import com.mixfa.freq_wars.internal.logic.player.component.PlayerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.weapon.component.WeaponComponent;
import org.junit.jupiter.api.Test;

import static com.mixfa.freq_wars.api.core.GameConstants.*;
import static org.junit.jupiter.api.Assertions.*;

class PlayerSystemTest {
    @Test
    void lethalDamageRespawnsPlayerAtCenterWithInventoryAndClearsMomentum() {
        var engine = new Engine();
        var system = new PlayerSystem(new EntityFactory(), null, new GameEvents());
        engine.addSystem(system);
        system.initialize(0);
        var player = system.getPlayer();
        var position = PositionComponent.mapper.get(player);
        var health = HealthComponent.mapper.get(player);
        var velocity = VelocityComponent.mapper.get(player);
        var weapon = WeaponComponent.mapper.get(player);
        PlayerComponent.mapper.get(player).inventory.put(ResourceType.WIRE, 4L);
        position.x = 400;
        position.y = 800;
        velocity.x = 120;
        velocity.y = -120;
        weapon.remainingCooldown = .8f;
        health.receiveDamage(health.maxHealth);

        engine.update(1f / TICKS_PER_SECOND);
        assertEquals(WORLD_WIDTH / 2, position.tilePosX());
        assertEquals(WORLD_HEIGHT / 2, position.tilePosY());
        assertEquals(position.x, velocity.previousX);
        assertEquals(position.y, velocity.previousY);
        assertEquals(0, velocity.x);
        assertEquals(0, velocity.y);
        assertEquals(health.maxHealth, health.health);
        assertEquals(0, weapon.remainingCooldown);
        assertEquals(4, system.carried(ResourceType.WIRE));
    }

    @Test
    void dashCostsEnergyAndNegativeVelocityDecelerates() {
        var state = new PlayerComponent();
        var velocity = new VelocityComponent();
        var position = PositionComponent.entity(500, 500);
        var player = new Entity().add(position).add(velocity).add(state);
        PlayerSystem.move(player, -1, 0, true, .25f);
        assertEquals(406, position.x);
        assertEquals(80, state.energy);
        PlayerSystem.move(player, 0, 0, false, .1f);
        assertEquals(81, state.energy);
        assertEquals(-40, velocity.x, .001f);
        state.energy = 0;
        PlayerSystem.move(player, -1, 0, true, .25f);
        assertEquals(372, position.x, .001f);
        assertEquals(2.5f, state.energy);
    }
}
