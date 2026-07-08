package com.mixfa.freq_wars.internal.utils;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.Structure;

@FunctionalInterface
public interface StructureHandler {
    StructureHandlerResult handleStructure(
            Entity entity,
            Engine engine,
            Structure structure,
            int x,
            int y
    );

    static StructureHandler combine(StructureHandler first, StructureHandler second) {
        return (entity, engine, structure, x, y) -> {
            var firstResult = first.handleStructure(entity, engine, structure, x, y);
            if (firstResult != StructureHandlerResult.BREAK)
                return second.handleStructure(entity, engine, structure, x, y);

            return firstResult;
        };
    }

    default StructureHandler combine(StructureHandler second) {
        return combine(this, second);
    }
}
