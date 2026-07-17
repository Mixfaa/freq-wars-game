package com.mixfa.freq_wars.internal.logic.core.function;


import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;


@FunctionalInterface
public interface StructureFinder {
    boolean check(
            Entity entity,
            Engine engine,
            StructureComponent structureComp,
            int x,
            int y
    );
}
