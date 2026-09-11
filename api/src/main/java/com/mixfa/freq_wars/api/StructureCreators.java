package com.mixfa.freq_wars.api;

import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.control.jammer.JammerControlUnit;
import com.mixfa.freq_wars.api.control.processor.ResourceProcessingUnit;
import com.mixfa.freq_wars.api.control.radar.RadarControlUnit;

public interface StructureCreators {
    interface Processor<T extends Structure> {
        T create(StructureControl structureControl, ResourceProcessingUnit rpu);
    }

    interface SimpleStructure<T extends Structure> {
        T create(StructureControl structureControl);
    }

    interface Jammer<T extends Structure> {
        T create(StructureControl structureControl, JammerControlUnit jammerControlUnit);
    }

    interface Radar<T extends Structure> {
        T create(StructureControl structureControl, RadarControlUnit radarControlUnit);
    }
}