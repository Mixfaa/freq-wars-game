package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.StructureType;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public interface LogicContext {
    List<StructureInfo> structureInfoList();

    record StructureInfo(
            float x,
            float y,
            int tileX,
            int tileY,
            StructureType structureType,
            BooleanSupplier isHealthyFunc,
            Entity ent) {

        public boolean isHealthy() {
            return isHealthyFunc.getAsBoolean();
        }
    }
}
