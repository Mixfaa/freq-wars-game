package com.mixfa.freq_wars.internal.logic.moving.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;

/** Actual world-space velocity, including steering. Previous position starts the tick's sweep. */
public final class VelocityComponent implements Component {
    public static final ComponentMapper<VelocityComponent> mapper = ComponentMapper.getFor(VelocityComponent.class);
    public float previousX, previousY;
    public float x, y;
}
