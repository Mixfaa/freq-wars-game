package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UpdatableLogicContext implements LogicContext {
    private final List<StructureInfo> structures = new ArrayList<>();
    private final List<StructureInfo> view = Collections.unmodifiableList(structures);

    @Override
    public List<StructureInfo> structureInfoList() {
        return view;
    }

    public void onStructureAdded(Entity entity) {
        var structure = StructureComponent.mapper.get(entity);
        var health = HealthComponent.mapper.get(entity);
        var pos = PositionComponent.mapper.get(entity);
        if (structure != null && health != null && pos != null)
            structures.add(new StructureInfo(entity, pos, structure.type, health));
    }

    public void onStructureRemoved(Entity entity) {
        var iter = structures.iterator();
        while (iter.hasNext()) {
            var info = iter.next();

            if (info.entity == entity) {
                info.removed = true;
                iter.remove();
                return;
            }
        }
    }
}
