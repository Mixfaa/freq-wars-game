package com.mixfa.freq_wars.internal.logic.spatial;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

import java.util.Arrays;

/**
 * Single-threaded point index in world coordinates. Rebuild at the start of a
 * query phase so movement and Ashley family changes are visible. Candidate
 * indices are valid until the next query. Callers apply exact range checks.
 */
public final class SpatialIndex {
    private final int cellWidth;
    private final int cellHeight;
    private final int columns;
    private final int rows;
    private static final int DIRECT_LIMIT = 32;
    private static final int ORDERED_SCAN_DIVISOR = 8;

    // One-based links let zero represent an empty cell.
    private final int[] heads;
    private final int[] counts;
    private Entity[] entities = new Entity[DIRECT_LIMIT];
    private int[] next = new int[DIRECT_LIMIT];
    private int[] matches = new int[DIRECT_LIMIT];
    private int size;
    private boolean indexed;
    private boolean direct;

    public SpatialIndex() {
        this(4);
    }

    public SpatialIndex(int cellTiles) {
        if (cellTiles < 1) throw new IllegalArgumentException("Cell size must be positive");
        cellWidth = GameConstants.TILE_WIDTH * cellTiles;
        cellHeight = GameConstants.TILE_HEIGHT * cellTiles;
        columns = Math.ceilDiv(GameConstants.WORLD_WIDTH, cellTiles);
        rows = Math.ceilDiv(GameConstants.WORLD_HEIGHT, cellTiles);
        heads = new int[columns * rows];
        counts = new int[heads.length];
    }

    public void clear() {
        Arrays.fill(entities, 0, size, null);
        size = 0;
        indexed = false;
    }

    public void add(Entity entity) {
        if (size == entities.length) {
            entities = Arrays.copyOf(entities, size * 2);
            next = new int[entities.length];
            matches = new int[entities.length];
        }
        entities[size++] = entity;
        indexed = false;
    }

    private int column(float x) {
        return Math.clamp((int) (x / cellWidth), 0, columns - 1);
    }

    private int row(float y) {
        return Math.clamp((int) (y / cellHeight), 0, rows - 1);
    }

    private void build() {
        Arrays.fill(heads, 0);
        Arrays.fill(counts, 0);
        for (int i = 0; i < size; i++) {
            var pos = PositionComponent.mapper.get(entities[i]);
            int cell = row(pos.y) * columns + column(pos.x);
            counts[cell]++;
            next[i] = heads[cell];
            heads[cell] = i + 1;
        }
        indexed = true;
    }

    public int query(float x, float y, float radius, boolean preserveOrder) {
        return collect(x, y, radius, preserveOrder, Integer.MAX_VALUE);
    }

    /** Approximate neighborhood for steering only. Bound work even at a crowded spawn. */
    public int sampleNeighbors(float x, float y, float radius) {
        return collect(x, y, radius, false, 8);
    }

    private int collect(float x, float y, float radius, boolean preserveOrder, int perCell) {
        direct = size <= DIRECT_LIMIT;
        if (direct) return size;
        if (!indexed) build();

        int left = column(x - radius);
        int right = column(x + radius);
        int bottom = row(y - radius);
        int top = row(y + radius);
        // When most candidates would have to be sorted, scanning in insertion
        // order is cheaper and preserves the order of all exact hits.
        if (preserveOrder) {
            int candidates = 0;
            for (int r = bottom; r <= top; r++) {
                for (int c = left; c <= right; c++)
                    candidates += counts[r * columns + c];
                if (candidates > size / ORDERED_SCAN_DIVISOR) {
                    direct = true;
                    return size;
                }
            }
        }
        int count = 0;
        for (int r = bottom; r <= top; r++) {
            for (int c = left; c <= right; c++) {
                int remaining = perCell;
                for (int link = heads[r * columns + c]; link != 0 && remaining-- > 0; link = next[link - 1])
                    matches[count++] = link - 1;
            }
        }
        if (preserveOrder) Arrays.sort(matches, 0, count);
        return count;
    }

    public Entity candidate(int index) {
        return entities[direct ? index : matches[index]];
    }
}
