package com.mixfa.freq_wars.internal.logic.health.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.internal.logic.core.function.FrequencyFunctions;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class HealthComponent implements Component {
    public float health;
    public float maxHealth;
    public FrequencyFunction healthFreqFunc;

    public boolean isWorking() {
        return (health / maxHealth) > 0.15;
    }

    public void receiveHeal(float heal) {
        this.health =
                Math.clamp(
                        this.health + heal,
                        0,
                        this.maxHealth
                );
    }

    public static HealthComponent forMiner() {
        return new HealthComponent(
                1000,
                1000,
                FrequencyFunctions.miner()
        );
    }

    public static HealthComponent forProcessor() {
        return new HealthComponent(
                1000,
                1000,
                FrequencyFunctions.processor()
        );
    }

    public static HealthComponent forStructure() {
        return new HealthComponent(
                1000,
                1000,
                FrequencyFunctions.structure()
        );
    }

    public void receiveDamage(float damage) {
        health -= damage;
        if (health <= 0)
            health = 0;
    }

    public static void checkWorking(Entity entity) {
        var healthCmp = HealthComponent.mapper.get(entity);
        if (healthCmp != null && !healthCmp.isWorking())
            throw new GameException("Structure can`t work, it is broken");
    }

    public static final ComponentMapper<HealthComponent> mapper = ComponentMapper.getFor(HealthComponent.class);

    public HealthComponent copy() {
        return new HealthComponent(health, maxHealth, healthFreqFunc);
    }
}