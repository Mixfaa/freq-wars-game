package com.mixfa.freq_wars.internal.logic.animation;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;

public final class AnimationSystem extends IteratingSystem {
    public static final int DRILL_FRAMES = 4;
    private static final float SWING_SECONDS = .3f;
    private final GameEvents events;
    private GameEvents.Subscription attacks, respawns;

    public AnimationSystem(GameEvents events) {
        super(Family.all(SwordSwingComponent.class).get());
        this.events = events;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        attacks = events.subscribe(GameEvent.WeaponUsed.class, attack -> {
            if (attack.weapon() == Weapon.SWORD) attack.attacker().add(new SwordSwingComponent());
        });
        respawns = events.subscribe(GameEvent.PlayerRespawned.class, event -> event.player().remove(SwordSwingComponent.class));
    }

    @Override
    public void removedFromEngine(Engine engine) {
        attacks.close();
        respawns.close();
        super.removedFromEngine(engine);
    }

    @Override
    protected void processEntity(Entity entity, float dt) {
        var swing = SwordSwingComponent.mapper.get(entity);
        swing.elapsed += dt;
        if (swing.elapsed >= SWING_SECONDS) entity.remove(SwordSwingComponent.class);
    }

    public static final class SwordSwingComponent implements Component {
        public static final ComponentMapper<SwordSwingComponent> mapper = ComponentMapper.getFor(SwordSwingComponent.class);
        private float elapsed;

        public float angle() {
            return 65 - 360 * elapsed / SWING_SECONDS;
        }

        public float gripX() {
            return 10 * MathUtils.cosDeg(angle());
        }

        public float gripY() {
            return 10 * MathUtils.sinDeg(angle());
        }
    }

    /** Returns -1 when the entity should use its base sprite. */
    public static int drillFrame(Entity entity) {
        var miner = MinerComponent.mapper.get(entity);
        if (miner == null) return -1;
        var health = HealthComponent.mapper.get(entity);
        if (health != null && !health.isWorking()) return -1;
        return (miner.timer.ticks() / 5) % DRILL_FRAMES;
    }
}
