package com.mixfa.freq_wars.internal.logic.enemy;

import com.mixfa.freq_wars.internal.logic.logic.LogicContext;
import com.mixfa.freq_wars.internal.utils.Vector2i;

public class DefaultEnemyLogic implements EnemyLogic {
    private static final Vector2i center = new Vector2i(64, 64);

    @Override
    public Vector2i pointOfInterest(float x, float y, LogicContext logicContext) {
        for (LogicContext.StructureInfo structureInfo : logicContext.structureInfoList())
            return new Vector2i(structureInfo.tileX(), structureInfo.tileY());
        return center;
    }
}
