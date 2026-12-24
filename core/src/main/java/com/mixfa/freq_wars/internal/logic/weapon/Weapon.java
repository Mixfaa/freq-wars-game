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

    public long cooldownTicks() {
        return (long) Math.ceil(GameConstants.TICKS_PER_SECOND / (double) weaponStat.attackSpeed());
    }
}
