package com.mixfa.freq_wars.api.model.nsdata;

public interface Copyable<T> {
    void copyTo(T dst);
}