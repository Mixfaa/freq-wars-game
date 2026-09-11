package com.mixfa.freq_wars.internal.logic.enemy;


import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;

public interface EnemyFactory {
    Entity createEnemyEntity(EnemyType type, float posX, float posY, AtlasManagerSystem atlasManagerSystem);
}