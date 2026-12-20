package com.mixfa.freq_wars.internal.logic.enemy;

import com.mixfa.freq_wars.internal.logic.logic.LogicContext;
import com.mixfa.freq_wars.internal.logic.logic.LogicContext.StructureInfo;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

public interface EnemyLogic {
    StructureInfo selectTarget(PositionComponent position, boolean flying, NavigationGrid grid,
                               LogicContext context, StructureInfo current);
}
