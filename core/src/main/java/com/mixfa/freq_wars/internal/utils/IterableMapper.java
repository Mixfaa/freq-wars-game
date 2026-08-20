package com.mixfa.freq_wars.internal.utils;

import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.function.Function;

public class IterableMapper<FROM, TO> implements Iterable<TO> {
    private final Iterable<? extends FROM> iterable;
    private final Function<? super FROM, ? extends TO> mapper;

    public IterableMapper(Iterable<? extends FROM> iterable, Function<? super FROM, ? extends TO> mapper) {
        this.iterable = iterable;
        this.mapper = mapper;
    }

    @NotNull
    @Override
    public Iterator<TO> iterator() {
        return new Iterator<TO>() {
            private final Iterator<? extends FROM> iterator = iterable.iterator();

            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }

            @Override
            public TO next() {
                return mapper.apply(iterator.next());
            }
        };
    }
}