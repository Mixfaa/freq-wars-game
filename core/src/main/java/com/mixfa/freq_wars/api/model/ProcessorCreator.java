package com.mixfa.freq_wars.api.model;

public interface ProcessorCreator<T extends Structure> {
    T create(Inventory inventory, ResourceProcessingUnit rpu);
}
