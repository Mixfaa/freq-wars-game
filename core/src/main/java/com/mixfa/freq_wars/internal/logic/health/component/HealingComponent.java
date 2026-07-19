package com.mixfa.freq_wars.internal.logic.health.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class HealingComponent implements Component {
    public float healingPerSecond;
    public float radius;

    public static HealingComponent defaultHealingComponent() {
        return new HealingComponent(
                100,
                Utils.tileToGamePosX(5)
        );
    }

    public static final ComponentMapper<HealingComponent> mapper = ComponentMapper.getFor(HealingComponent.class);
}