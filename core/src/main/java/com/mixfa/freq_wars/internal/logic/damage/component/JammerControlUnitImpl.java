package com.mixfa.freq_wars.internal.logic.damage.component;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;


public class JammerControlUnitImpl extends ControlUnitImpl implements JammerControlUnit {
    private final Entity entity;
    private final DamageComponent damageComponent;
    private final DamageSystem damageSystem;

    public JammerControlUnitImpl(Entity entity, DamageComponent damageComponent, DamageSystem damageSystem) {
        super(entity);
        this.entity = entity;
        this.damageComponent = damageComponent;
        this.damageSystem = damageSystem;
    }

    @Override
    public FrequencyFunction frequencyFunction() {
        return damageComponent.damageFreqFunc;
    }

    @Override
    public void setFrequencyFunction(FrequencyFunction frequencyFunction) {
        damageSystem.updateFrequency(entity, frequencyFunction);
    }
}