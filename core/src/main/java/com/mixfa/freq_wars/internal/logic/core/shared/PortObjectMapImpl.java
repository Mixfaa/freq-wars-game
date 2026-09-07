package com.mixfa.freq_wars.internal.logic.core.shared;

import com.carrotsearch.hppc.IntObjectHashMap;
import com.carrotsearch.hppc.cursors.IntObjectCursor;
import com.mixfa.freq_wars.api.model.Utils;
import com.mixfa.freq_wars.api.model.nsdata.ConnectionsDependent;
import com.mixfa.freq_wars.api.model.nsdata.PortObjectMap;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

public class PortObjectMapImpl<T> implements PortObjectMap<T>, Iterable<IntObjectCursor<T>>, ConnectionsDependent {
    private final IntObjectHashMap<T> map = new IntObjectHashMap<>();

    @Override
    public T get(int structId) {
        return map.get(structId);
    }

    @Override
    public void delete(int structId) {
        map.remove(structId);
    }

    @Override
    public T getOrDefault(int structId, T defaultValue) {
        return map.getOrDefault(structId, defaultValue);
    }

    @Override
    public void put(int structId, T value) {
        map.put(structId, value);
    }

    @NotNull
    @Override
    public Iterator<IntObjectCursor<T>> iterator() {
        return map.iterator();
    }

    @Override
    public void copyTo(PortObjectMap<T> dst) {
        if (dst instanceof PortObjectMapImpl<T> impl) {
            impl.map.clear();
            impl.map.putAll(map);
        }
    }

    @Override
    public void updateConnections(int[] connections) {
        map.removeAll(it -> Utils.arrayNotContains(connections, it));
    }
}