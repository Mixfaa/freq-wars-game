package com.mixfa.freq_wars.internal.logic.player;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.VelocityComponent;
import com.mixfa.freq_wars.internal.logic.player.component.PlayerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;
import com.mixfa.freq_wars.internal.logic.weapon.component.WeaponComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;

import static com.mixfa.freq_wars.api.core.GameConstants.*;

public final class PlayerSystem extends EntitySystem implements InitializableSystem {
    private static final float SPEED = 120;
    private final EntityFactory entities;
    @Getter
    private Entity player;
    private int horizontal, vertical;
    private boolean dash;
    private int pendingAttacks;
    private long currentTick;

    private final StructureSystem structureSystem;
    private final GameEvents events;

    public PlayerSystem(EntityFactory entities, StructureSystem structureSystem, GameEvents events) {
        this.entities = entities;
        this.structureSystem = structureSystem;
        this.events = events;
    }

    @Override
    public void initialize(int seed) {
        currentTick = 0;
        horizontal = vertical = 0;
        dash = false;
        pendingAttacks = 0;
        player = entities.createPlayerEntity(0)
            .add(new PlayerComponent())
            .add(new WeaponComponent(Weapon.SWORD))
            .add(new VelocityComponent())
            .add(new HealthComponent(1000, 1000))
            .add(PositionComponent.tile(WORLD_WIDTH / 2 + 1, WORLD_HEIGHT / 2, PositionType.DYNAMIC));
        getEngine().addEntity(player);
    }

    public long carried(ResourceType type) {
        return PlayerComponent.mapper.get(player).inventory.getOrDefault(type, 0L);
    }

    public boolean inTransferRange(Entity structure) {
        var position = PositionComponent.mapper.get(structure);
        return position != null && Utils.distance(PositionComponent.mapper.get(player), position) < 5 * TILE_WIDTH;
    }

    private void checkStructPositionForTransfer(Entity structure) {
        if (!inTransferRange(structure)) throw new GameException("Structure is too far");
    }

    public void takeResourcesFrom(Entity structEnt, ResourceType type, long amount) {
        if (amount <= 0) return;
        checkStructPositionForTransfer(structEnt);

        structureSystem.takeOrThrow(type, amount, structEnt);

        var playerCmp = PlayerComponent.mapper.get(player);
        playerCmp.inventory.compute(type, (_, v) -> v == null ? amount : v + amount);
    }

    public void putResourcesTo(Entity structEnt, ResourceType type, long amount) {
        if (amount <= 0) return;
        var playerCmp = PlayerComponent.mapper.get(player);
        var available = playerCmp.inventory.getOrDefault(type, 0L);
        if (available < amount)
            throw new GameException("Not enough resources");

        checkStructPositionForTransfer(structEnt);

        if (amount > StructureComponent.mapper.get(structEnt).structControl.freeInventorySpace())
            throw new GameException("Not enough space in structure");

        structureSystem.putOrThrow(type, amount, structEnt);
        playerCmp.inventory.put(type, available - amount);
    }

    // A rendered frame may run zero or several simulation ticks.
    public void sampleInput(MovementKeys keys, boolean enabled) {
        if (!enabled) {
            horizontal = vertical = 0;
            dash = false;
            pendingAttacks = 0;
            return;
        }
        horizontal = keys.horizontal();
        vertical = keys.vertical();
        dash |= keys.dashPressed();
        if (keys.attackPressed()) pendingAttacks++;
    }

    private static float accelerate(float speed, float target, float dt) {
        float change = SPEED * dt / (target == 0 ? .15f : .25f);
        return speed + Math.clamp(target - speed, -change, change);
    }

    @Override
    public void update(float dt) {
        if (player == null) return;
        currentTick++;
        var health = HealthComponent.mapper.get(player);
        if (health.health <= 0) {
            var pos = PositionComponent.mapper.get(player);
            var velocity = VelocityComponent.mapper.get(player);
            pos.x = Utils.tileToGamePosX(WORLD_WIDTH / 2);
            pos.y = Utils.tileToGamePosY(WORLD_HEIGHT / 2);
            velocity.previousX = pos.x;
            velocity.previousY = pos.y;
            velocity.x = velocity.y = 0;
            health.health = health.maxHealth;
            WeaponComponent.mapper.get(player).hasAttacked = false;
            dash = false;
            pendingAttacks = 0;
            events.publish(new GameEvent.PlayerRespawned(player));
            return;
        }
        move(player, horizontal, vertical, dash, dt);
        dash = false;
        while (pendingAttacks > 0) {
            pendingAttacks--;
            events.publish(new GameEvent.AttackRequest(currentTick));
        }
    }

    static void move(Entity player, int dx, int dy, boolean dash, float dt) {
        var p = PositionComponent.mapper.get(player);
        var v = VelocityComponent.mapper.get(player);
        var state = PlayerComponent.mapper.get(player);
        state.energy = Math.min(100, state.energy + state.energyGain * dt);
        float speed = dx != 0 && dy != 0 ? SPEED / (float) Math.sqrt(2) : SPEED;
        v.previousX = p.x;
        v.previousY = p.y;
        v.x = accelerate(v.x, dx * speed, dt);
        v.y = accelerate(v.y, dy * speed, dt);
        if (dash && state.energy >= 20 && (dx != 0 || dy != 0)) {
            state.energy -= 20;
            p.x += 64 * dx * speed / SPEED;
            p.y += 64 * dy * speed / SPEED;
        }
        p.x = Math.clamp(p.x + v.x * dt, TILE_WIDTH_HALF, WORLD_WIDTH * TILE_WIDTH - TILE_WIDTH_HALF);
        p.y = Math.clamp(p.y + v.y * dt, TILE_HEIGHT_HALF, WORLD_HEIGHT * TILE_HEIGHT - TILE_HEIGHT_HALF);
    }
}
