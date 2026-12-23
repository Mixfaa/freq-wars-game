package com.mixfa.freq_wars.internal.logic.spatial;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.IntArray;

import java.util.AbstractList;
import java.util.Objects;
import java.util.RandomAccess;

/**
 * Reusable candidate view for one caller. Other queries can run on the same index
 * during iteration. Consume this view before reusing it or refreshing its index.
 */
public final class SpatialQuery extends AbstractList<Entity> implements RandomAccess {
    private final IntArray matches = new IntArray();
    private Entity[] entities;
    private int size;
    private boolean direct;

    void reset(Entity[] entities, int size, boolean direct) {
        this.entities = entities;
        this.size = size;
        this.direct = direct;
        matches.clear();
        modCount++;
    }

    void addMatch(int ordinal) {
        matches.add(ordinal);
    }

    void sortMatches() {
        matches.sort();
    }

    @Override
    public Entity get(int index) {
        Objects.checkIndex(index, size());
        return entities[direct ? index : matches.get(index)];
    }

    @Override
    public int size() {
        return direct ? size : matches.size;
    }
}
