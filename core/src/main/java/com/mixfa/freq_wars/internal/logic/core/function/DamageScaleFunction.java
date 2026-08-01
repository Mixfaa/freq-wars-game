package com.mixfa.freq_wars.internal.logic.core.function;


import lombok.Getter;

public sealed interface DamageScaleFunction permits DamageScaleFunction.LinearDamageScaleFunction {
    float damage(float maxDamage, float maxRadius, float distanceToEntity);

    final class LinearDamageScaleFunction implements DamageScaleFunction {
        @Getter
        private static final DamageScaleFunction instance = new LinearDamageScaleFunction();
        private LinearDamageScaleFunction() {}

        @Override
        public float damage(float maxDamage, float maxRadius, float distanceToEntity) {
            if (distanceToEntity >= maxRadius || distanceToEntity <= 0f)
                return 0f;

            return maxDamage * (1.0f - (distanceToEntity / maxRadius));
        }
    }
}
