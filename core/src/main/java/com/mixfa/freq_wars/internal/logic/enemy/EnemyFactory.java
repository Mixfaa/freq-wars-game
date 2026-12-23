package com.mixfa.freq_wars.internal.logic.enemy;


import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.EnemyType;

public interface EnemyFactory {
    Entity createEnemyEntity(EnemyType type, float posX, float posY);
}