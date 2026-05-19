package com.mixfa.freq_wars.api.model;

public interface StructureCreators {
    public static interface Miner<T extends Structure> {
        T create(Inventory inventory);
    }

    public static interface Processor<T extends Structure> {
        T create(Inventory inventory, ResourceProcessingUnit rpu);
    }
}
