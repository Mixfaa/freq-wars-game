package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.EntitySystem;

public class KeybindSystem extends EntitySystem {
    private final UIRenderingSystem uiRenderingSystem;
    public KeybindSystem(UIRenderingSystem uiRenderingSystem) {
        this.uiRenderingSystem = uiRenderingSystem;
    }

    @Override
    public void update(float deltaTime) {

    }
}
