package com.mixfa.freq_wars.internal.logic.damage.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.internal.logic.core.function.DamageFunction;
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

    public static final FrequencyFunction defaultFrequencyFunction = x -> (float) Math.sin(x);
    public static final DamageFunction linearDamageFunction = (maxDamage, maxRadius, distanceToEntity) -> {
        if (distanceToEntity >= maxRadius || distanceToEntity <= 0f)
            return 0f;

        return maxDamage * (1.0f - (distanceToEntity / maxRadius));
    };

    public static DamageComponent jammer() {
        return new DamageComponent(
                150,
                10 * 32,
                linearDamageFunction,
                defaultFrequencyFunction
        );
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