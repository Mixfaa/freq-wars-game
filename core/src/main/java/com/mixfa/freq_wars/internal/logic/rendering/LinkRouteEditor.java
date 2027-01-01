package com.mixfa.freq_wars.internal.logic.rendering;

import com.mixfa.freq_wars.api.core.GameConstants;

import java.util.Arrays;

/**
 * Pure orthogonal tile-path editing operations that preserve pinned endpoints and strict 90-degree bends at cell centers.
 * Paths are represented as packed integer tile coordinate arrays {@code [x0, y0, x1, y1, ...]}.
 */
public final class LinkRouteEditor {
    public static final int MAX_INTERIOR_BENDS = 32;

    private LinkRouteEditor() {
    }

    /**
     * Slides segment {@code segmentIndex} perpendicular to its axis to align with {@code (targetX, targetY)}.
     * Pinned start/end anchor vertices stay fixed by introducing a clean 90-degree step when needed.
     */
    public static int[] dragSegment(int[] base, int segmentIndex, int targetX, int targetY) {
        int pointCount = base.length / 2;
        if (pointCount < 2 || segmentIndex < 0 || segmentIndex >= pointCount - 1) return base;

        int tx = clampX(targetX);
        int ty = clampY(targetY);

        int ax = base[segmentIndex * 2];
        int ay = base[segmentIndex * 2 + 1];
        int bx = base[(segmentIndex + 1) * 2];
        int by = base[(segmentIndex + 1) * 2 + 1];
        boolean horizontal = ay == by;
        int last = pointCount - 1;

        if (horizontal) {
            if (ty == ay) return base;
            var out = new IntBuffer(base.length + 4);
            for (int i = 0; i < segmentIndex; i++) out.add(base[i * 2], base[i * 2 + 1]);
            if (segmentIndex == 0) out.add(ax, ay);
            out.add(ax, ty);
            out.add(bx, ty);
            if (segmentIndex + 1 == last) out.add(bx, by);
            for (int i = segmentIndex + 2; i < pointCount; i++) out.add(base[i * 2], base[i * 2 + 1]);
            return clampComplexity(normalize(out.toArray()), base);
        } else {
            if (tx == ax) return base;
            var out = new IntBuffer(base.length + 4);
            for (int i = 0; i < segmentIndex; i++) out.add(base[i * 2], base[i * 2 + 1]);
            if (segmentIndex == 0) out.add(ax, ay);
            out.add(tx, ay);
            out.add(tx, by);
            if (segmentIndex + 1 == last) out.add(bx, by);
            for (int i = segmentIndex + 2; i < pointCount; i++) out.add(base[i * 2], base[i * 2 + 1]);
            return clampComplexity(normalize(out.toArray()), base);
        }
    }

    /**
     * Moves an interior 90-degree corner {@code cornerIndex} in 2D to {@code (targetX, targetY)}
     * while keeping both adjacent segments axis-aligned and endpoints pinned.
     */
    public static int[] dragCorner(int[] base, int cornerIndex, int targetX, int targetY) {
        int pointCount = base.length / 2;
        if (pointCount < 3 || cornerIndex <= 0 || cornerIndex >= pointCount - 1) return base;

        int tx = clampX(targetX);
        int ty = clampY(targetY);
        int cx = base[cornerIndex * 2];
        int cy = base[cornerIndex * 2 + 1];
        if (tx == cx && ty == cy) return base;

        int ax = base[(cornerIndex - 1) * 2];
        int ay = base[(cornerIndex - 1) * 2 + 1];
        int bx = base[(cornerIndex + 1) * 2];
        int by = base[(cornerIndex + 1) * 2 + 1];
        int last = pointCount - 1;
        boolean incomingHorizontal = ay == cy;

        var out = new IntBuffer(base.length + 4);
        for (int i = 0; i < cornerIndex - 1; i++) out.add(base[i * 2], base[i * 2 + 1]);
        if (incomingHorizontal) {
            if (cornerIndex - 1 == 0) out.add(ax, ay);
            out.add(ax, ty);
            out.add(tx, ty);
            out.add(tx, by);
            if (cornerIndex + 1 == last) out.add(bx, by);
        } else {
            if (cornerIndex - 1 == 0) out.add(ax, ay);
            out.add(tx, ay);
            out.add(tx, ty);
            out.add(bx, ty);
            if (cornerIndex + 1 == last) out.add(bx, by);
        }
        for (int i = cornerIndex + 2; i < pointCount; i++) out.add(base[i * 2], base[i * 2 + 1]);
        return clampComplexity(normalize(out.toArray()), base);
    }

    /**
     * Inserts a local orthogonal detour jog centered around {@code (grabX, grabY)} on {@code segmentIndex},
     * allowing a wire to bend cleanly around an obstacle in one drag gesture.
     */
    public static int[] splitSegment(int[] base, int segmentIndex, int grabX, int grabY, int targetX, int targetY) {
        int pointCount = base.length / 2;
        if (pointCount < 2 || segmentIndex < 0 || segmentIndex >= pointCount - 1) return base;

        int tx = clampX(targetX);
        int ty = clampY(targetY);

        int ax = base[segmentIndex * 2];
        int ay = base[segmentIndex * 2 + 1];
        int bx = base[(segmentIndex + 1) * 2];
        int by = base[(segmentIndex + 1) * 2 + 1];
        boolean horizontal = ay == by;

        if (horizontal) {
            if (ty == ay) return base;
            int minX = Math.min(ax, bx);
            int maxX = Math.max(ax, bx);
            int gx = Math.clamp(grabX, minX, maxX);
            int lo = Math.max(minX, gx - 1);
            int hi = Math.min(maxX, gx + 1);
            int firstX = ax < bx ? lo : hi;
            int secondX = ax < bx ? hi : lo;

            var out = new IntBuffer(base.length + 8);
            for (int i = 0; i <= segmentIndex; i++) out.add(base[i * 2], base[i * 2 + 1]);
            out.add(firstX, ay);
            out.add(firstX, ty);
            out.add(secondX, ty);
            out.add(secondX, by);
            for (int i = segmentIndex + 1; i < pointCount; i++) out.add(base[i * 2], base[i * 2 + 1]);
            return clampComplexity(normalize(out.toArray()), base);
        } else {
            if (tx == ax) return base;
            int minY = Math.min(ay, by);
            int maxY = Math.max(ay, by);
            int gy = Math.clamp(grabY, minY, maxY);
            int lo = Math.max(minY, gy - 1);
            int hi = Math.min(maxY, gy + 1);
            int firstY = ay < by ? lo : hi;
            int secondY = ay < by ? hi : lo;

            var out = new IntBuffer(base.length + 8);
            for (int i = 0; i <= segmentIndex; i++) out.add(base[i * 2], base[i * 2 + 1]);
            out.add(ax, firstY);
            out.add(tx, firstY);
            out.add(tx, secondY);
            out.add(bx, secondY);
            for (int i = segmentIndex + 1; i < pointCount; i++) out.add(base[i * 2], base[i * 2 + 1]);
            return clampComplexity(normalize(out.toArray()), base);
        }
    }

    /**
     * Simplifies an orthogonal tile path by repeatedly removing consecutive duplicates and collinear vertices
     * (including 180-degree backtracking spikes), while preserving start and end anchors.
     */
    public static int[] normalize(int[] raw) {
        if (raw == null || raw.length < 4) return raw;
        int[] xs = new int[raw.length / 2];
        int[] ys = new int[raw.length / 2];
        int n = raw.length / 2;
        for (int i = 0; i < n; i++) {
            xs[i] = raw[i * 2];
            ys[i] = raw[i * 2 + 1];
        }

        boolean changed = true;
        while (changed && n > 2) {
            changed = false;
            // Pass 1: drop consecutive duplicate vertices.
            int write = 1;
            for (int i = 1; i < n; i++) {
                if (xs[i] == xs[write - 1] && ys[i] == ys[write - 1]) {
                    changed = true;
                } else {
                    xs[write] = xs[i];
                    ys[write] = ys[i];
                    write++;
                }
            }
            n = write;
            if (n <= 2) break;

            // Pass 2: drop interior vertices that are collinear with their immediate neighbors.
            write = 1;
            for (int i = 1; i < n - 1; i++) {
                boolean sameX = xs[write - 1] == xs[i] && xs[i] == xs[i + 1];
                boolean sameY = ys[write - 1] == ys[i] && ys[i] == ys[i + 1];
                if (sameX || sameY) {
                    changed = true;
                } else {
                    xs[write] = xs[i];
                    ys[write] = ys[i];
                    write++;
                }
            }
            xs[write] = xs[n - 1];
            ys[write] = ys[n - 1];
            n = write + 1;
        }

        int[] result = new int[n * 2];
        for (int i = 0; i < n; i++) {
            result[i * 2] = xs[i];
            result[i * 2 + 1] = ys[i];
        }
        return result;
    }

    /** Extracts only the interior bends (excluding start and end anchors) for storage in {@code LinkRoutes}. */
    public static int[] extractInteriorBends(int[] fullTilePath) {
        if (fullTilePath == null || fullTilePath.length <= 4) return new int[0];
        return Arrays.copyOfRange(fullTilePath, 2, fullTilePath.length - 2);
    }

    private static int[] clampComplexity(int[] candidate, int[] fallback) {
        int interiorBends = Math.max(0, candidate.length / 2 - 2);
        return interiorBends > MAX_INTERIOR_BENDS ? fallback : candidate;
    }

    private static int clampX(int x) {
        return Math.clamp(x, 0, GameConstants.WORLD_WIDTH - 1);
    }

    private static int clampY(int y) {
        return Math.clamp(y, 0, GameConstants.WORLD_HEIGHT - 1);
    }

    private static final class IntBuffer {
        private int[] data;
        private int size;

        IntBuffer(int capacity) {
            data = new int[Math.max(8, capacity)];
        }

        void add(int x, int y) {
            if (size + 2 > data.length) data = Arrays.copyOf(data, data.length * 2);
            data[size++] = x;
            data[size++] = y;
        }

        int[] toArray() {
            return Arrays.copyOf(data, size);
        }
    }
}
