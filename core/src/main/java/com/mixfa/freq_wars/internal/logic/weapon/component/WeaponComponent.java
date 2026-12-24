package com.mixfa.freq_wars.internal.logic.weapon.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WeaponComponent implements Component {
    public final Weapon weapon;
    public long lastAttackTick;
    public boolean hasAttacked;

    public static final ComponentMapper<WeaponComponent> mapper = ComponentMapper.getFor(WeaponComponent.class);
}
