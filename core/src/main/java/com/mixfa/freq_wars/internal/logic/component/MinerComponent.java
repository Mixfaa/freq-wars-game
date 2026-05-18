package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.Miner;
import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class MinerComponent implements Component {
    public int extractionRate = 1;
    public float stateTime = 0;
    public ResourceType resourceType;
    public Miner miner;

    public MinerComponent(int extractionRate, ResourceType resourceType, Miner miner) {
        this(extractionRate, 0, resourceType, miner);
    }

    public static final ComponentMapper<MinerComponent> mapper = ComponentMapper.getFor(MinerComponent.class);
}
