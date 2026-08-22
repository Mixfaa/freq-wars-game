package com.mixfa.freq_wars.internal.logic.jammer.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;

public class JammerComponent implements Component {
    public static final float DAMAGE_ANGLE = 45.f;
    public float angle;

    public static final ComponentMapper<JammerComponent> mapper = ComponentMapper.getFor(JammerComponent.class);
}