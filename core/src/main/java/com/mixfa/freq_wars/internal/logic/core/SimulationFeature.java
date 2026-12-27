package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;

/** A cohesive simulation slice that installs its systems into a session engine. */
@FunctionalInterface
public interface SimulationFeature {
    void install(Engine engine);
}
