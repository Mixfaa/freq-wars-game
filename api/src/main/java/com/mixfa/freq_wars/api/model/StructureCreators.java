package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.api.model.control.JammerControlUnit;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

public interface StructureCreators {
    interface Processor<T extends Structure> {
        T create(Inventory inventory, ResourceProcessingUnit rpu);
    }

    interface SimpleStructure<T extends Structure> {
        T create(Inventory inventory);
    }

    interface Jammer<T extends Structure> {
        T create(Inventory inventory, JammerControlUnit jammerControlUnit);
    }
}