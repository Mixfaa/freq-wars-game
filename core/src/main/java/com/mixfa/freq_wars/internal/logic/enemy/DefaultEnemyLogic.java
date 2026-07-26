package com.mixfa.freq_wars.internal.logic.enemy;

import com.mixfa.freq_wars.internal.logic.logic.LogicContext;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import static com.mixfa.freq_wars.internal.utils.Utils.random;

public class DefaultEnemyLogic implements EnemyLogic {
    private static final Vector2i center = new Vector2i(64, 64);

    @Override
    public Vector2i pointOfInterest(float x, float y, LogicContext logicContext) {
        var list = logicContext.structureInfoList();
        if (list.isEmpty()) return center;

        for (int i = 0; i < 5; i++) {
            var struct = list.get(
                    random.nextInt(0, list.size())
            );
            if (!struct.isHealthy())
                continue;
            return new Vector2i(
                    struct.tileX(),
                    struct.tileY()
            );
        }

        return center;
    }
}
