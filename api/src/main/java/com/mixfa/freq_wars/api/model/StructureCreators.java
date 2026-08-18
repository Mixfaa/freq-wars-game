package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;
import com.mixfa.freq_wars.api.model.control.radar.RadarControlUnit;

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