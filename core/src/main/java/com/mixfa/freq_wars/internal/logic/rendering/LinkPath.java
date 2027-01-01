package com.mixfa.freq_wars.internal.logic.rendering;

import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.LinkRoutes;

import java.util.Arrays;

/**
 * Computes axis-aligned (90-degree) connection paths whose vertices and bends lie strictly on tile cell centers.
 * Supports both default automatic Z-routing and user-edited custom orthogonal routes.
 * Reusable to avoid per-frame allocations in rendering loops.
 */
public final class LinkPath {
    public static final int MAX_POINTS = 4;
    private static final int INITIAL_CAPACITY = 16;

    private float[] xs = new float[INITIAL_CAPACITY];
    private float[] ys = new float[INITIAL_CAPACITY];
    private int[] tileXs = new int[INITIAL_CAPACITY];
    private int[] tileYs = new int[INITIAL_CAPACITY];
    private int pointCount;
    private float totalLength;
    private float minX;
    private float maxX;
    private float minY;
    private float maxY;

    public static final class Sample {
        public float x;
        public float y;
        public float ux;
        public float uy;
        public float angle;
    }

    public static boolean areNeighbors(PositionComponent first, PositionComponent second) {
        return first.x <= second.x + second.width && second.x <= first.x + first.width
                && first.y <= second.y + second.height && second.y <= first.y + first.height;
    }

    public boolean route(PositionComponent from, PositionComponent to) {
        return route(from, to, null, false);
    }

    public boolean route(int fromId, PositionComponent from, int toId, PositionComponent to, LinkRoutes routes) {
        int[] custom = routes == null ? null : routes.get(fromId, toId);
        return route(from, to, custom, fromId > toId);
    }

    public boolean route(PositionComponent from, PositionComponent to, int[] customBends, boolean reverseBends) {
        int fromSpanX = tileSpan(from.width, GameConstants.TILE_WIDTH);
        int fromSpanY = tileSpan(from.height, GameConstants.TILE_HEIGHT);
        int toSpanX = tileSpan(to.width, GameConstants.TILE_WIDTH);
        int toSpanY = tileSpan(to.height, GameConstants.TILE_HEIGHT);

        int fromTileX = from.tilePosX();
        int fromTileY = from.tilePosY();
        int toTileX = to.tilePosX();
        int toTileY = to.tilePosY();

        float fromCenterX = fromTileX + (fromSpanX - 1) * 0.5f;
        float fromCenterY = fromTileY + (fromSpanY - 1) * 0.5f;
        float toCenterX = toTileX + (toSpanX - 1) * 0.5f;
        float toCenterY = toTileY + (toSpanY - 1) * 0.5f;

        int startX = anchorTile(fromTileX, fromSpanX, fromCenterX, toCenterX);
        int startY = anchorTile(fromTileY, fromSpanY, fromCenterY, toCenterY);
        int endX = anchorTile(toTileX, toSpanX, toCenterX, fromCenterX);
        int endY = anchorTile(toTileY, toSpanY, toCenterY, fromCenterY);

        if (customBends != null && routeCustomTiles(startX, startY, endX, endY, customBends, reverseBends)) {
            return true;
        }
        return routeTiles(startX, startY, endX, endY);
    }

    public boolean routeToTile(PositionComponent from, int toTileX, int toTileY) {
        int fromSpanX = tileSpan(from.width, GameConstants.TILE_WIDTH);
        int fromSpanY = tileSpan(from.height, GameConstants.TILE_HEIGHT);
        int fromTileX = from.tilePosX();
        int fromTileY = from.tilePosY();

        float fromCenterX = fromTileX + (fromSpanX - 1) * 0.5f;
        float fromCenterY = fromTileY + (fromSpanY - 1) * 0.5f;

        int startX = anchorTile(fromTileX, fromSpanX, fromCenterX, toTileX);
        int startY = anchorTile(fromTileY, fromSpanY, fromCenterY, toTileY);

        return routeTiles(startX, startY, toTileX, toTileY);
    }

    public boolean routeTiles(int x1, int y1, int x2, int y2) {
        pointCount = 0;
        totalLength = 0f;
        if (x1 == x2 && y1 == y2) return false;

        addTileCenter(x1, y1);
        if (x1 != x2 && y1 != y2) {
            int dx = Math.abs(x2 - x1);
            int dy = Math.abs(y2 - y1);
            if (dx >= dy) {
                int midX = Math.floorDiv(x1 + x2, 2);
                addTileCenter(midX, y1);
                addTileCenter(midX, y2);
            } else {
                int midY = Math.floorDiv(y1 + y2, 2);
                addTileCenter(x1, midY);
                addTileCenter(x2, midY);
            }
        }
        addTileCenter(x2, y2);
        return finalizePath();
    }

    private boolean routeCustomTiles(int x1, int y1, int x2, int y2, int[] bends, boolean reverse) {
        if ((bends.length & 1) != 0) return false;
        pointCount = 0;
        totalLength = 0f;
        if (x1 == x2 && y1 == y2) return false;

        addTileCenter(x1, y1);
        int bendCount = bends.length / 2;
        if (reverse) {
            for (int i = bendCount - 1; i >= 0; i--) {
                addTileCenter(bends[i * 2], bends[i * 2 + 1]);
            }
        } else {
            for (int i = 0; i < bendCount; i++) {
                addTileCenter(bends[i * 2], bends[i * 2 + 1]);
            }
        }
        addTileCenter(x2, y2);

        if (pointCount < 2) {
            pointCount = 0;
            return false;
        }
        for (int i = 1; i < pointCount; i++) {
            boolean horizontal = tileYs[i] == tileYs[i - 1] && tileXs[i] != tileXs[i - 1];
            boolean vertical = tileXs[i] == tileXs[i - 1] && tileYs[i] != tileYs[i - 1];
            if (!(horizontal ^ vertical)) {
                pointCount = 0;
                return false;
            }
        }
        return finalizePath();
    }

    private boolean finalizePath() {
        if (pointCount < 2) {
            pointCount = 0;
            return false;
        }

        minX = maxX = xs[0];
        minY = maxY = ys[0];
        totalLength = 0f;
        for (int i = 1; i < pointCount; i++) {
            float x = xs[i];
            float y = ys[i];
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
            totalLength += Math.abs(x - xs[i - 1]) + Math.abs(y - ys[i - 1]);
        }
        return totalLength >= 1e-3f;
    }

    public int[] copyTilePath() {
        int[] packed = new int[pointCount * 2];
        for (int i = 0; i < pointCount; i++) {
            packed[i * 2] = tileXs[i];
            packed[i * 2 + 1] = tileYs[i];
        }
        return packed;
    }

    public boolean matchesDefaultRoute(PositionComponent from, PositionComponent to, int[] fullTilePath) {
        if (!route(from, to)) return false;
        if (fullTilePath == null || fullTilePath.length != pointCount * 2) return false;
        for (int i = 0; i < pointCount; i++) {
            if (tileXs[i] != fullTilePath[i * 2] || tileYs[i] != fullTilePath[i * 2 + 1]) return false;
        }
        return true;
    }

    /**
     * Computes a parallel offset polyline at signed left-normal distance {@code offset}.
     * At every 90-degree corner, consecutive offset lines meet at an exact miter vertex.
     */
    public void offsetPolyline(float offset, float[] outX, float[] outY) {
        int segCount = pointCount - 1;
        for (int i = 0; i < pointCount; i++) {
            float nx = 0f;
            float ny = 0f;
            if (i > 0) {
                float ux = Math.signum(xs[i] - xs[i - 1]);
                float uy = Math.signum(ys[i] - ys[i - 1]);
                nx += -uy;
                ny += ux;
            }
            if (i < segCount) {
                float ux = Math.signum(xs[i + 1] - xs[i]);
                float uy = Math.signum(ys[i + 1] - ys[i]);
                nx += -uy;
                ny += ux;
            }
            outX[i] = xs[i] + nx * offset;
            outY[i] = ys[i] + ny * offset;
        }
    }

    public void sampleAt(float distance, Sample out) {
        float remaining = Math.clamp(distance, 0f, totalLength);
        int segCount = pointCount - 1;
        for (int s = 0; s < segCount; s++) {
            float x0 = xs[s];
            float y0 = ys[s];
            float dx = xs[s + 1] - x0;
            float dy = ys[s + 1] - y0;
            float segLen = Math.abs(dx) + Math.abs(dy);
            if (remaining <= segLen || s == segCount - 1) {
                float ux = Math.signum(dx);
                float uy = Math.signum(dy);
                float clamped = Math.min(remaining, segLen);
                out.x = x0 + ux * clamped;
                out.y = y0 + uy * clamped;
                out.ux = ux;
                out.uy = uy;
                out.angle = axisAngle(ux, uy);
                return;
            }
            remaining -= segLen;
        }
    }

    public float distanceToSegment(float wx, float wy, int segmentIndex) {
        float x0 = xs[segmentIndex];
        float y0 = ys[segmentIndex];
        float x1 = xs[segmentIndex + 1];
        float y1 = ys[segmentIndex + 1];
        if (y0 == y1) {
            float lo = Math.min(x0, x1);
            float hi = Math.max(x0, x1);
            float dx = wx < lo ? lo - wx : (wx > hi ? wx - hi : 0f);
            float dy = wy - y0;
            return (float) Math.hypot(dx, dy);
        }
        float lo = Math.min(y0, y1);
        float hi = Math.max(y0, y1);
        float dx = wx - x0;
        float dy = wy < lo ? lo - wy : (wy > hi ? wy - hi : 0f);
        return (float) Math.hypot(dx, dy);
    }

    public float[] xs() { return xs; }
    public float[] ys() { return ys; }
    public float x(int index) { return xs[index]; }
    public float y(int index) { return ys[index]; }
    public int tileX(int index) { return tileXs[index]; }
    public int tileY(int index) { return tileYs[index]; }
    public int pointCount() { return pointCount; }
    public int segmentCount() { return Math.max(0, pointCount - 1); }
    public float totalLength() { return totalLength; }
    public float minX() { return minX; }
    public float maxX() { return maxX; }
    public float minY() { return minY; }
    public float maxY() { return maxY; }

    public static float axisAngle(float ux, float uy) {
        if (ux > 0f) return 0f;
        if (ux < 0f) return 180f;
        return uy >= 0f ? 90f : -90f;
    }

    private void addTileCenter(int tileX, int tileY) {
        if (pointCount > 0 && tileXs[pointCount - 1] == tileX && tileYs[pointCount - 1] == tileY) return;
        ensureCapacity(pointCount + 1);
        tileXs[pointCount] = tileX;
        tileYs[pointCount] = tileY;
        xs[pointCount] = tileX * GameConstants.TILE_WIDTH + GameConstants.TILE_WIDTH_HALF;
        ys[pointCount] = tileY * GameConstants.TILE_HEIGHT + GameConstants.TILE_HEIGHT_HALF;
        pointCount++;
    }

    private void ensureCapacity(int needed) {
        if (needed <= xs.length) return;
        int next = Math.max(needed, xs.length * 2);
        xs = Arrays.copyOf(xs, next);
        ys = Arrays.copyOf(ys, next);
        tileXs = Arrays.copyOf(tileXs, next);
        tileYs = Arrays.copyOf(tileYs, next);
    }

    private static int tileSpan(float size, int tileSize) {
        return Math.max(1, Math.round(size / tileSize));
    }

    private static int anchorTile(int originTile, int span, float selfCenter, float otherCenter) {
        if ((span & 1) == 1) return originTile + span / 2;
        return originTile + (otherCenter >= selfCenter ? span / 2 : span / 2 - 1);
    }
}
