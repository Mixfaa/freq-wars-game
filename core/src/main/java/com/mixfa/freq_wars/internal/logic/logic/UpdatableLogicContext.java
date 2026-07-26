package com.mixfa.freq_wars.internal.logic.logic;


import java.util.LinkedList;
import java.util.List;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public class UpdatableLogicContext implements LogicContext {
    private final List<StructureInfo> infoList = new LinkedList<>();

    @Override
    public List<StructureInfo> structureInfoList() {
        return infoList;
    }

    public void onStructureAdded(Entity entity) {
        var stuctComp = StructureComponent.mapper.get(entity);
        var healthCmp = HealthComponent.mapper.get(entity);
        var posComp = PositionComponent.mapper.get(entity);
        if (posComp == null || stuctComp == null)
            return;

        infoList.add(new StructureInfo(
                posComp.x,
                posComp.y,
                posComp.tilePosX(),
                posComp.tilePosY(),
                stuctComp.type,
                () -> healthCmp != null && healthCmp.isWorking(),
                entity
        ));
    }

    public void onStructureRemoved(Entity entity) {
        var iter = infoList.iterator();
        while (iter.hasNext()) {
            StructureInfo info = iter.next();
            if (info.ent() == entity)
                iter.remove();
        }
    }

}
