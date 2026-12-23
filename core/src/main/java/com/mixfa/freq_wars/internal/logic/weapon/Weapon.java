package com.mixfa.freq_wars.internal.logic.weapon;

import com.mixfa.freq_wars.api.core.GameConstants;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Weapon {
    SWORD(new WeaponStat.WeaponStatImpl(
        100f,
        1f,
        5 * GameConstants.TILE_WIDTH,
        true
    ));

    public final WeaponStat weaponStat;

    public float cooldownSeconds() {
        return 1f / weaponStat.attackSpeed();
    }
}
