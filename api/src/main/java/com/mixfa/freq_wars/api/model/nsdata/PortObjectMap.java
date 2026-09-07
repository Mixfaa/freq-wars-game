package com.mixfa.freq_wars.api.model.nsdata;

import com.carrotsearch.hppc.cursors.IntObjectCursor;

public interface PortObjectMap<T> extends Iterable<IntObjectCursor<T>>, Copyable<PortObjectMap<T>>, ConnectionsDependent {
    T get(int structId);

    void put(int structId, T value);

    void delete(int structId);

    T getOrDefault(int structId, T defaultValue);
}