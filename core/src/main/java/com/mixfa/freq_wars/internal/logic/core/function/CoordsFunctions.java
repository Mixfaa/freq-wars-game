package com.mixfa.freq_wars.internal.logic.core.function;

public final class CoordsFunctions {
    private CoordsFunctions() {}

    @FunctionalInterface
    public interface CoordsConsumer {
        void accept(int x, int y);
    }

    @FunctionalInterface
    public interface CoordsFunction<T> {
        T apply(int x, int y);
    }

}