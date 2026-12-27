package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.core.SimulationFeature;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.MiningSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;

/** Installs production-related systems in their established simulation order. */
public final class ProductionFeature implements SimulationFeature {
    private final GameEvents events;
    private final StructureSystem structureSystem;
    private final StructureUpdateSystem structureUpdateSystem;
    private final CloudStorageSystem cloudStorageSystem;

    public ProductionFeature(
            GameEvents events,
            StructureSystem structureSystem,
            StructureUpdateSystem structureUpdateSystem,
            CloudStorageSystem cloudStorageSystem
    ) {
        this.events = events;
        this.structureSystem = structureSystem;
        this.structureUpdateSystem = structureUpdateSystem;
        this.cloudStorageSystem = cloudStorageSystem;
    }

    @Override
    public void install(Engine engine) {
        engine.addSystem(new ProductionStats(events));
        engine.addSystem(new MiningSystem(structureSystem, structureUpdateSystem));
        engine.addSystem(new ResourceProcessingSystem(structureSystem, structureUpdateSystem, cloudStorageSystem));
    }
}
