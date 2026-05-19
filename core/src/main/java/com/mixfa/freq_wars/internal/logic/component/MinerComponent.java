package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.MinerLevel;
import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class MinerComponent implements Component {
    public MinerLevel level = MinerLevel.LEVEL_1;
    public float stateTime = 0;
    public ResourceType resourceType;

    public MinerComponent(MinerLevel level, ResourceType resourceType) {
        this(level, 0, resourceType);
    }

    public static final ComponentMapper<MinerComponent> mapper = ComponentMapper.getFor(MinerComponent.class);
}
