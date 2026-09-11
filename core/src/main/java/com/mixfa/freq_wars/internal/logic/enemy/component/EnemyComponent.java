package com.mixfa.freq_wars.internal.logic.enemy.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.time.Timer;
import com.mixfa.freq_wars.internal.logic.enemy.EnemyLogic;


public class EnemyComponent implements Component {
    public final EnemyType enemyType;
    public final EnemyLogic enemyLogic;

    public Timer logicTimer;

    public EnemyComponent(EnemyType enemyType, EnemyLogic enemyLogic, Timer logicTimer) {
        this.enemyType = enemyType;
        this.enemyLogic = enemyLogic;
        this.logicTimer = logicTimer;
    }

    public static final ComponentMapper<EnemyComponent> mapper = ComponentMapper.getFor(EnemyComponent.class);
}