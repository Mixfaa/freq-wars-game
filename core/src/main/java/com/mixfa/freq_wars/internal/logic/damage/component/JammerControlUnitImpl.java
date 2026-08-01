package com.mixfa.freq_wars.internal.logic.damage.component;

import com.badlogic.ashley.core.Entity;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import lombok.RequiredArgsConstructor;

import java.io.ByteArrayOutputStream;

@RequiredArgsConstructor
public class JammerControlUnitImpl implements JammerControlUnit {
    private final Entity entity;
    private final DamageComponent damageComponent;
    private final DamageSystem damageSystem;

    @Override
    public FrequencyFunction frequencyFunction() {
        return damageComponent.damageFreqFunc;
    }

    @Override
    public void setFrequencyFunction(FrequencyFunction frequencyFunction) {
        damageSystem.updateFrequency(entity, frequencyFunction);
    }
}