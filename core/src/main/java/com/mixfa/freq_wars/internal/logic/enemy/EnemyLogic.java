package com.mixfa.freq_wars.internal.logic.enemy;

import com.mixfa.freq_wars.internal.logic.logic.LogicContext;
import com.mixfa.freq_wars.internal.utils.Vector2i;

public interface EnemyLogic {
    Vector2i pointOfInterest(float x, float y, LogicContext logicContext);
}
