package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.StructController;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

public interface StructureCreators {
    interface Processor<T extends Structure> {
        T create(StructController structController, ResourceProcessingUnit rpu);
    }

    interface SimpleStructure<T extends Structure> {
        T create(StructController structController);
    }

    interface Jammer<T extends Structure> {
        T create(StructController structController, JammerControlUnit jammerControlUnit);
    }
}