package com.mixfa.freq_wars.api.model;

public interface ProcessorCreator {
    Structure create(Inventory inventory, ResourceProcessingUnit rpu);
}
