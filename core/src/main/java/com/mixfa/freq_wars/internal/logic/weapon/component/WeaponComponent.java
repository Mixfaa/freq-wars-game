package com.mixfa.freq_wars.internal.logic.weapon.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class WeaponComponent implements Component {
    public Weapon weapon;
    public float remainingCooldown;

    public static final ComponentMapper<WeaponComponent> mapper = ComponentMapper.getFor(WeaponComponent.class);
}
