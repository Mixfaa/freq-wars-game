package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.List;
import java.util.Set;

public interface NetworkStructure {
    String name();

    StructureType structureType();

    Set<? extends NetworkStructure> connections();

    List<NetworkStructData> data();

    boolean isWorking();

    default boolean isCloudStorage() {
        return false;
    }
}