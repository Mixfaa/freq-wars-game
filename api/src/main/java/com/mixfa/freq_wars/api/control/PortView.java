package com.mixfa.freq_wars.api.control;

import java.util.function.Predicate;

public interface PortView<T> extends Iterable<T> {
    int size();

    boolean isEmpty();

    boolean contains(T node);

    T get(int index);

    T findById(int id);

    default T selectFirstOrNull(Predicate<T> portSelector) {
        for (var port : this)
            if (portSelector.test(port)) return port;
        return null;
    }
}
