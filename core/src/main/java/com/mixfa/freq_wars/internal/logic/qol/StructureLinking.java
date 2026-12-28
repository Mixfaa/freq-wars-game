package com.mixfa.freq_wars.internal.logic.qol;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

public class StructureLinking  {
    private final StructureControlImpl originStructure;


    public StructureLinking(StructureControlImpl structureControl) {
        this.originStructure = structureControl;
    }

    public boolean link(Entity entity) {
        var structCtrl = StructureComponent.mapper.get(entity);
        if (structCtrl == null) return false;
        return structCtrl.structControl.shareSettingsFrom(originStructure);
    }

}
