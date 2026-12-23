package com.mixfa.freq_wars.internal.logic.weapon;

public interface WeaponStat {
    float damage();

    float attackSpeed();

    float range();

    boolean isMelee();

    record WeaponStatImpl(
        float damage,
        float attackSpeed,
        float range,
        boolean isMelee
    ) implements WeaponStat { }
}
