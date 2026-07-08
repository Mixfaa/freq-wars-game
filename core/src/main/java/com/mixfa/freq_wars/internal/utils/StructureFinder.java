package com.mixfa.freq_wars.internal.utils;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.Structure;

@FunctionalInterface
public interface StructureFinder {
    boolean check(
            Entity entity,
            Engine engine,
            Structure structure,
            int x,
            int y
    );
}
