package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.NetworkStructure;

public interface Ports<T extends NetworkStructure> extends Iterable<T> {
    int size();

    boolean isEmpty();

    boolean hasFreePorts();

    void connect(T node);

    void disconnect(T node);

    boolean contains(T node);

    T get(int index);
}