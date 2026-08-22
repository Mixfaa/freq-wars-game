package com.mixfa.freq_wars.internal.utils;

import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class RectanglePositionsIterable implements Iterable<Vector2i> {
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public RectanglePositionsIterable(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @NotNull
    @Override
    public Iterator<Vector2i> iterator() {
        return new Iterator<>() {
            private int index = 0;
            private final int total = width * height;
            @Override
            public boolean hasNext() {
                return index < total;
            }

            @Override
            public Vector2i next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                int localX = index % width;
                int localY = index / width;

                index++;

                return new Vector2i(x + localX, y + localY);
            }
        };
    }
}