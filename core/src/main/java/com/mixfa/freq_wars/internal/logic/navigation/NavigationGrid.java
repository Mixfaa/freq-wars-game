package com.mixfa.freq_wars.internal.logic.navigation;

import com.badlogic.gdx.utils.IntArray;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Terrain connectivity and shared reverse Dijkstra fields for one world.
 * Structures are attackable destinations, not terrain obstacles.
 * All queries and scratch storage belong to the simulation thread.
 */
public final class NavigationGrid {
    // Cardinal directions first, with each direction beside its opposite.
    private static final int[] DX = {1, -1, 0,  0, 1, -1, -1,  1};
    private static final int[] DY = {0,  0, 1, -1, 1, -1,  1, -1};
    private static final int CARDINAL_COUNT = 4;
    private static final int STRAIGHT = 10;
    private static final int DIAGONAL = 14;
    private static final int MAX_FIELDS = 64;
    private static final int BUILDS_PER_TICK = 2;
    public static final int PENDING = -2;
    private final ArrayDeque<Integer> requests = new ArrayDeque<>();
    private final boolean[] queued;
    private int buildsLeft;
    private final int width;
    private final int height;
    private final int[] offsets;
    private final byte[] exits;
    private final int[] regions;

    private final Field[] byGoal;
    private final Field[] cache = new Field[MAX_FIELDS];
    private int fieldCount;
    private long clock;
    private final IntArray[] buckets = new IntArray[DIAGONAL + 1];

    private static final class Field {
        final int[] cost;
        final byte[] direction;
        int goal;
        long lastUsed;

        Field(int tiles) {
            cost = new int[tiles];
            direction = new byte[tiles];
        }
    }

    public NavigationGrid(WorldMapTile[][] tiles) {
        width = tiles.length;
        height = width == 0 ? 0 : tiles[0].length;
        offsets = new int[DX.length];
        Arrays.setAll(offsets, d -> DX[d] + DY[d] * width);
        exits = new byte[width * height];
        regions = new int[exits.length];
        byGoal = new Field[exits.length];
        queued = new boolean[exits.length];
        Arrays.setAll(buckets, i -> new IntArray(false, 64));
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = tile(x, y);
                if (tiles[x][y].isObstacle()) {
                    regions[i] = -1;
                    continue;
                }
                exits[i] = exitsAt(tiles, x, y);
            }
        }
        labelRegions();
    }

    private byte exitsAt(WorldMapTile[][] tiles, int x, int y) {
        int mask = 0;
        for (int d = 0; d < offsets.length; d++) {
            int nx = x + DX[d];
            int ny = y + DY[d];
            if (!open(tiles, nx, ny)) continue;
            // A diagonal must clear both sides of the corner.
            if (d >= CARDINAL_COUNT && (!open(tiles, nx, y) || !open(tiles, x, ny))) continue;
            mask |= 1 << d;
        }
        return (byte) mask;
    }

    private boolean hasExit(int tile, int direction) {
        return (exits[tile] & (1 << direction)) != 0;
    }

    private boolean open(WorldMapTile[][] tiles, int x, int y) {
        return tile(x, y) >= 0 && !tiles[x][y].isObstacle();
    }

    public int tile(int x, int y) {
        return x < 0 || y < 0 || x >= width || y >= height ? -1 : y * width + x;
    }

    public int x(int tile) { return tile % width; }
    public int y(int tile) { return tile / width; }

    private void labelRegions() {
        // Every legal diagonal is also reachable by two cardinal steps.
        int[] queue = new int[regions.length];
        for (int i = 0; i < regions.length; i++) {
            if (regions[i] != 0) continue;
            regions[i] = i + 1;
            queue[0] = i;
            int tail = 1;
            for (int head = 0; head < tail; head++) {
                int current = queue[head];
                for (int d = 0; d < CARDINAL_COUNT; d++) {
                    if (!hasExit(current, d)) continue;
                    int neighbor = current + offsets[d];
                    if (regions[neighbor] == 0) {
                        regions[neighbor] = i + 1;
                        queue[tail++] = neighbor;
                    }
                }
            }
        }
    }

    public boolean reachable(int start, int goal) {
        return start >= 0 && start < regions.length && goal >= 0 && goal < regions.length
                && regions[start] > 0 && regions[start] == regions[goal];
    }

    public boolean canStep(int from, int to) {
        if (!reachable(from, to)) return false;
        return from == to || hasStep(from, to);
    }

    private boolean hasStep(int from, int to) {
        for (int d = 0; d < offsets.length; d++) {
            if (from + offsets[d] == to && hasExit(from, d)) return true;
        }
        return false;
    }

    /** Give previously deferred goals priority so later units cannot starve. */
    public void beginTick() {
        buildsLeft = BUILDS_PER_TICK;
        while (buildsLeft > 0 && !requests.isEmpty()) {
            int goal = requests.removeFirst();
            queued[goal] = false;
            if (byGoal[goal] == null) {
                field(goal);
                buildsLeft--;
            }
        }
    }

    /** Request one waypoint. A crowded cold start may defer a new field until another tick. */
    public int requestStep(int start, int goal) {
        if (!reachable(start, goal)) return -1;
        if (start == goal) return goal;
        if (byGoal[goal] == null) {
            int step = clearRoute(start, goal);
            if (step >= 0) return step;
            if (buildsLeft == 0) {
                if (!queued[goal]) {
                    requests.addLast(goal);
                    queued[goal] = true;
                }
                return PENDING;
            }
            buildsLeft--;
        }
        return nextTile(start, goal);
    }

    // An unobstructed diagonal-then-straight route attains the octile lower bound.
    // Check the entire route before committing to its first step.
    private int clearRoute(int start, int goal) {
        int dx = x(goal) - x(start);
        int dy = y(goal) - y(start);
        int current = start;
        int first = -1;
        while (current != goal) {
            int sx = Integer.signum(dx);
            int sy = Integer.signum(dy);
            int next = current + sx + sy * width;
            if (!hasStep(current, next)) return -1;
            if (current == start) first = next;
            current = next;
            dx -= sx;
            dy -= sy;
        }
        return first;
    }

    int nextTile(int start, int goal) {
        if (!reachable(start, goal)) return -1;
        if (start == goal) return goal;
        return start + offsets[field(goal).direction[start]];
    }

    int cost(int start, int goal) {
        return reachable(start, goal) ? field(goal).cost[start] : -1;
    }

    int cachedFields() { return fieldCount; }

    private Field field(int goal) {
        Field field = byGoal[goal];
        if (field == null) {
            field = acquireField();
            field.goal = goal;
            build(field);
            byGoal[goal] = field;
        }
        field.lastUsed = ++clock;
        return field;
    }

    private Field acquireField() {
        if (fieldCount < cache.length) {
            Field field = new Field(exits.length);
            cache[fieldCount++] = field;
            return field;
        }
        Field oldest = cache[0];
        for (Field entry : cache) {
            if (entry.lastUsed < oldest.lastUsed) oldest = entry;
        }
        byGoal[oldest.goal] = null;
        return oldest;
    }

    private void build(Field field) {
        // Edge weights are bounded by 14, so 15 circular buckets suffice.
        // A cheaper relaxation can leave a stale entry in a later bucket.
        Arrays.fill(field.cost, Integer.MAX_VALUE);
        field.cost[field.goal] = 0;
        buckets[0].add(field.goal);
        int pending = 1;
        for (int distance = 0; pending > 0; distance++) {
            var bucket = buckets[distance % buckets.length];
            while (bucket.size > 0) {
                int current = bucket.pop();
                pending--;
                if (field.cost[current] != distance) continue;
                for (int mask = Byte.toUnsignedInt(exits[current]); mask != 0; mask &= mask - 1) {
                    int direction = Integer.numberOfTrailingZeros(mask);
                    int neighbor = current + offsets[direction];
                    int cost = distance + (direction < CARDINAL_COUNT ? STRAIGHT : DIAGONAL);
                    if (cost >= field.cost[neighbor]) continue;
                    field.cost[neighbor] = cost;
                    // Opposite directions are stored in adjacent pairs.
                    field.direction[neighbor] = (byte) (direction ^ 1);
                    buckets[cost % buckets.length].add(neighbor);
                    pending++;
                }
            }
        }
    }
}
