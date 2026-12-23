package com.mixfa.freq_wars.internal.logic.controlunit;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.control.ControlUnit;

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
        controlUnitComponent.isEnabledData.value = true;
    }

    @Override
    public void disable() {
        controlUnitComponent.isEnabledData.value = false;
    }

    @Override
    public boolean isEnabled() {
        return controlUnitComponent.isEnabledData.value && !controlUnitComponent.powerLost;
    }
}