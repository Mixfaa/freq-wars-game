package com.mixfa.freq_wars.internal.logic.player.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;

import java.util.HashMap;
import java.util.Map;

public class PlayerComponent implements Component {
    public float energy = 100f;
    public float energyGain = 10f;
    public float targetX = 0;
    public float targetY = 0;
    public final Map<ResourceType, Long> inventory = new HashMap<>();

    public static final ComponentMapper<PlayerComponent> mapper = ComponentMapper.getFor(PlayerComponent.class);
}
