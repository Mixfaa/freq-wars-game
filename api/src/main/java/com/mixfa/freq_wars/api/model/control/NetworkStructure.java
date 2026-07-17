package com.mixfa.freq_wars.api.model.control;

import java.util.Set;

import com.mixfa.freq_wars.api.model.StructureType;

public interface NetworkStructure {
    String name();

    StructureType structureType();

    Set<? extends NetworkStructure> connections();
    
    boolean isWorking();

    default boolean isCloudStorage() {
        return false;
    }
}
