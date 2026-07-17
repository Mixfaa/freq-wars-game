package com.mixfa.freq_wars.internal.logic.core.function;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;


@FunctionalInterface
public interface StructureHandler {
    StructureHandlerResult handleStructure(
            Entity entity,
            Engine engine,
            StructureComponent structureComp,
            int x,
            int y
    );

    static StructureHandler combine(StructureHandler first, StructureHandler second) {
        return (entity, engine, structureComp, x, y) -> {
            var firstResult = first.handleStructure(entity, engine, structureComp, x, y);
            if (firstResult != StructureHandlerResult.BREAK)
                return second.handleStructure(entity, engine, structureComp, x, y);

            return firstResult;
        };
    }

    default StructureHandler combine(StructureHandler second) {
        return combine(this, second);
    }
}
