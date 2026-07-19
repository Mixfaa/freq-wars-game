package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.NetworkStructure;

public interface Ports<T extends NetworkStructure> extends Iterable<T> {

    int size();

    boolean hasFreePorts();

    NetworkStructure get(int index);

    boolean contains(NetworkStructure struct);
}