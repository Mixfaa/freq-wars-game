package com.mixfa.freq_wars.internal.logic.controlunit;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.control.ControlUnit;

public abstract class ControlUnitImpl implements ControlUnit {
    private final ControlUnitComponent controlUnitComponent;

    public ControlUnitImpl(Entity entity) {
        this(ControlUnitComponent.mapper.get(entity));
    }

    public ControlUnitImpl(ControlUnitComponent controlUnitComponent) {
        this.controlUnitComponent = controlUnitComponent;
    }

    @Override
    public void enable() {
        controlUnitComponent.enabled = true;
    }

    @Override
    public void disable() {
        controlUnitComponent.enabled = false;
    }

    @Override
    public boolean isEnabled() {
        return controlUnitComponent.enabled;
    }
}