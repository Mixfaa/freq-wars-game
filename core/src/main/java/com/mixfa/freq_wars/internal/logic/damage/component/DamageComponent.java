package com.mixfa.freq_wars.internal.logic.damage.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.core.function.DamageFunction;
import com.mixfa.freq_wars.internal.logic.core.function.FrequencyFunction;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DamageComponent implements Component {
    public float maxDamage;
    public float maxRadius;
    public DamageFunction damageFunc;
    public FrequencyFunction damageFreqFunc;

    public float calculateDamage(float distance, float delta) {
        return delta * damageFunc.damage(maxDamage, maxRadius, distance);
    }

    public static final ComponentMapper<DamageComponent> mapper = ComponentMapper.getFor(DamageComponent.class);

    public DamageComponent copy() {
        return new DamageComponent(
                maxDamage,
                maxRadius,
                damageFunc,
                damageFreqFunc
        );
    }
}
