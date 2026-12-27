package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.core.SimulationFeature;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;

/** Installs the power and research systems for one simulation session. */
public final class EconomyFeature implements SimulationFeature {
    private final CloudStorageSystem cloudStorageSystem;
    private final StructureSystem structureSystem;

    public EconomyFeature(CloudStorageSystem cloudStorageSystem, StructureSystem structureSystem) {
        this.cloudStorageSystem = cloudStorageSystem;
        this.structureSystem = structureSystem;
    }

    @Override
    public void install(Engine engine) {
        engine.addSystem(new PowerSystem());
        engine.addSystem(new ResearchSystem(cloudStorageSystem, structureSystem));
    }
}
