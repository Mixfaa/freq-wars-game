package com.mixfa.freq_wars.api.model.control;

import java.util.List;
import java.util.Set;

import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;

public interface Router extends Structure {

    <T extends NetworkStructure> T route(T thizz, T signalSource,
            Set<T> connections, List<T> table, ResourceType type,
            long amount, DataHolder data);

    // NetworkStructure route(
    // NetworkStructure thizz,
    // NetworkStructure signalSource,
    // Set<? extends NetworkStructure> connections,
    // List<? extends NetworkStructure> table,
    // ResourceType type, long amount, DataHolder data);
}
