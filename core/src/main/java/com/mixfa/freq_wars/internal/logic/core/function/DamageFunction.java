package com.mixfa.freq_wars.internal.logic.core.function;


@FunctionalInterface
public interface DamageFunction {
    float damage(float maxDamage, float maxRadius, float distanceToEntity);
}
