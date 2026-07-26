package com.mixfa.freq_wars.api.model.control;

@FunctionalInterface
public interface OnTickListener {
    void onTick(float deltaTime);
}
