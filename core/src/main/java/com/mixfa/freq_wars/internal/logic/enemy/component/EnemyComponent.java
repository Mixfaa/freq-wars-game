package com.mixfa.freq_wars.internal.logic.enemy.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.internal.logic.enemy.EnemyLogic;
import com.mixfa.freq_wars.internal.logic.logic.LogicContext.StructureInfo;

public class EnemyComponent implements Component {
    public enum State { SEARCHING, APPROACHING, ATTACKING, DEAD }

    public static final ComponentMapper<EnemyComponent> mapper = ComponentMapper.getFor(EnemyComponent.class);
    public final EnemyType enemyType;
    public final EnemyLogic enemyLogic;
    public transient StructureInfo target;
    public State state = State.SEARCHING;

    public EnemyComponent(EnemyType enemyType, EnemyLogic enemyLogic) {
        this.enemyType = enemyType;
        this.enemyLogic = enemyLogic;
    }
}
