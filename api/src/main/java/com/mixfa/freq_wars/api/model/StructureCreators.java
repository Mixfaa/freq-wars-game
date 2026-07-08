package com.mixfa.freq_wars.api.model;

public interface StructureCreators {
    interface Miner<T extends Structure> {
        T create(Inventory inventory);
    }

    interface Processor<T extends Structure> {
        T create(Inventory inventory, ResourceProcessingUnit rpu);
    }
}
