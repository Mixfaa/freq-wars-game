package com.mixfa.freq_wars.internal.logic.frequency.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.frequency.FrequencyOverlap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FrequencyOverlapComponent implements Component {
    public final Map<Entity, List<FrequencyOverlap>> damaingOverlaps = new HashMap<>();

    public static final ComponentMapper<FrequencyOverlapComponent> mapper = ComponentMapper.getFor(FrequencyOverlapComponent.class);
}
