package com.mixfa.freq_wars.internal.utils;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.function.Function;
import java.util.function.Supplier;

public class IterableMapper<FROM, TO> implements Iterable<TO> {
    private final Supplier<Iterator<? extends FROM>> iterableSupplier;
    private final Function<? super FROM, ? extends TO> mapper;

    public IterableMapper(Supplier<Iterator<? extends FROM>> iterableSupplier, Function<? super FROM, ? extends TO> mapper) {
        this.iterableSupplier = iterableSupplier;
        this.mapper = mapper;
    }

    @NotNull
    @Override
    public Iterator<TO> iterator() {
        return new Itr(iterableSupplier.get());
    }

    @RequiredArgsConstructor
    private class Itr implements Iterator<TO> {
        private final Iterator<? extends FROM> iterator;

        @Override
        public boolean hasNext() {
            return iterator.hasNext();
        }

        @Override
        public TO next() {
            return mapper.apply(iterator.next());
        }
    }
}