package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.StructureType;

import java.util.List;

public interface LogicContext {
    List<StructureInfo> structureInfoList();

    record StructureInfo(
            float x,
            float y,
            int tileX,
            int tileY,
            StructureType structureType,
            Entity ent) {
    }
}
