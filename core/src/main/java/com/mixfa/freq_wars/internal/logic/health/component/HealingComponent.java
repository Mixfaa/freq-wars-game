package com.mixfa.freq_wars.internal.logic.health.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class HealingComponent implements Component {
    public float healingPerSec;
    public float radius;

    public static final ComponentMapper<HealingComponent> mapper = ComponentMapper.getFor(HealingComponent.class);
}