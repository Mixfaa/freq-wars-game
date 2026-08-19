package com.mixfa.freq_wars.internal.logic.controlunit;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

public class ControlUnitComponent implements Component {
    public NetworkStructData.BooleanData isEnabledData = new NetworkStructData.BooleanData("Control unit component", true);

    public static final ComponentMapper<ControlUnitComponent> mapper = ComponentMapper.getFor(ControlUnitComponent.class);
}