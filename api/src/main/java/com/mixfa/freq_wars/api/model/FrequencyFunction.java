package com.mixfa.freq_wars.api.model;

import lombok.Getter;

public sealed interface FrequencyFunction {
    float frequency(float x);

    final class SinFreqFunction implements FrequencyFunction {
        @Getter
        private static final FrequencyFunction instance = new SinFreqFunction();

        private SinFreqFunction() {
        }

        @Override
        public float frequency(float x) {
            return (float) Math.sin(x);
        }
    }

    record EnemyDamageFreqFunction(
            float speed,
            float min,
            float max
    ) implements FrequencyFunction {

        @Override
        public float frequency(float x) {
            return (float) (((max - min) / 2.f) * Math.sin(x * speed) + ((min + max) / 2.f));
        }
    }

    record StaticFreqFunction(float freq) implements FrequencyFunction {
        @Override
        public float frequency(float x) {
            return freq;
        }
    }
}