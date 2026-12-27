package com.mixfa.freq_wars.internal.logic.player;

import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.logic.animation.AnimationSystem.SwordSwingComponent;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Simulation;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.lwjgl.glfw.GLFW.*;

class MovementKeysTest {
    @Test
    void heldKeysDriveAllFourDirectionsThroughTheSimulation() {
        var engine = new Engine();
        var events = new GameEvents();
        var system = new PlayerSystem(new EntityFactory(), new StructureSystem(null, null, events), events);
        engine.addSystem(system);
        system.initialize(0);
        var position = PositionComponent.mapper.get(engine.getEntities().first());
        var held = new HashSet<Integer>();
        var keys = new MovementKeys(held::contains, _ -> false);
        int[][] directions = {{GLFW_KEY_W, 0, 1}, {GLFW_KEY_A, -1, 0},
                {GLFW_KEY_S, 0, -1}, {GLFW_KEY_D, 1, 0}};
        for (int[] direction : directions) {
            float x = position.x, y = position.y;
            held.add(direction[0]);
            system.sampleInput(keys, false);
            engine.update(1f / 60);
            assertEquals(x, position.x);
            assertEquals(y, position.y);
            system.sampleInput(keys, true);
            for (int i = 0; i < 60; i++) engine.update(1f / 60);
            assertEquals(direction[1], Math.signum(position.x - x));
            assertEquals(direction[2], Math.signum(position.y - y));
            held.clear();
            system.sampleInput(keys, true);
            for (int i = 0; i < 12; i++) engine.update(1f / 60);
        }
    }

    @Test
    void eachFPressPublishesOneAttackOnTheNextEnabledTick() {
        var engine = new Engine();
        var events = new GameEvents();
        var system = new PlayerSystem(new EntityFactory(), new StructureSystem(null, null, events), events);
        engine.addSystem(system);
        system.initialize(0);
        var attacks = new ArrayList<GameEvent.AttackRequest>();
        events.subscribe(GameEvent.AttackRequest.class, attacks::add);
        var pressed = new HashSet<Integer>();
        var keys = new MovementKeys(_ -> false, pressed::contains);

        pressed.add(Input.Keys.F);
        system.sampleInput(keys, true);
        pressed.clear();
        system.sampleInput(keys, true);
        pressed.add(Input.Keys.F);
        system.sampleInput(keys, true);
        assertEquals(0, attacks.size());
        engine.update(1f / 60);
        engine.update(1f / 60);
        assertEquals(2, attacks.size());

        system.sampleInput(keys, true);
        system.sampleInput(keys, false);
        pressed.clear();
        system.sampleInput(keys, true);
        engine.update(1f / 60);
        assertEquals(2, attacks.size());
    }

    @Test
    void swingAdvancesOnAcceptedAttacksAndEndsOnTimeoutOrRespawn() {
        var engine = new Engine();
        try (var simulation = new Simulation(engine, (_, _, _, _) -> {}, null)) {
            simulation.reset(42);
            var players = engine.getSystem(PlayerSystem.class);
            var player = players.getPlayer();
            var attack = new MovementKeys(_ -> false, key -> key == Input.Keys.F);
            players.sampleInput(attack, true);
            simulation.tick();
            assertEquals(45f, SwordSwingComponent.mapper.get(player).angle(), .001f);

            players.sampleInput(attack, true);
            simulation.tick();
            assertEquals(25f, SwordSwingComponent.mapper.get(player).angle(), .001f);
            for (int i = 2; i < 18; i++) simulation.tick();
            assertNull(SwordSwingComponent.mapper.get(player));

            for (int i = 18; i < 61; i++) simulation.tick();
            players.sampleInput(attack, true);
            simulation.tick();
            assertEquals(45f, SwordSwingComponent.mapper.get(player).angle(), .001f);
            var health = HealthComponent.mapper.get(player);
            health.receiveDamage(health.maxHealth);
            simulation.tick();
            assertNull(SwordSwingComponent.mapper.get(player));
        }
    }

    @Test
    void opposingKeysCancelAndReleaseImmediatelyRestoresTheOtherDirection() {
        var held = new HashSet<Integer>();
        var keys = new MovementKeys(held::contains, _ -> false);
        held.add(GLFW_KEY_A);
        held.add(GLFW_KEY_D);
        assertEquals(0, keys.horizontal());
        held.remove(GLFW_KEY_D);
        assertEquals(-1, keys.horizontal());
        held.add(GLFW_KEY_S);
        assertEquals(-1, keys.vertical());
    }
}
