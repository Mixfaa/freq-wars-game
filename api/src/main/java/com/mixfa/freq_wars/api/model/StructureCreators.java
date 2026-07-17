package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

public interface StructureCreators {
    interface Miner<T extends Structure> {
        T create(Inventory inventory);
    }

    interface Processor<T extends Structure> {
        T create(Inventory inventory, ResourceProcessingUnit rpu);
    }

    interface SimpleStructure<T extends Structure> {
        T create(Inventory inventory);
    }
}
