package com.mixfa.freq_wars.internal.logic.controlunit;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;

public class ControlUnitComponent implements Component {
    public boolean enabled;

    public static final ComponentMapper<ControlUnitComponent> mapper = ComponentMapper.getFor(ControlUnitComponent.class);
}