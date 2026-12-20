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
    private static final int EAST = 1, WEST = 2, NORTH = 4, SOUTH = 8;
    private static final int NORTH_EAST = 16, SOUTH_WEST = 32, NORTH_WEST = 64, SOUTH_EAST = 128;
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
        offsets = new int[]{1, -1, width, -width, width + 1, -width - 1, width - 1, 1 - width};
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
                boolean east = open(tiles, x + 1, y);
                boolean west = open(tiles, x - 1, y);
                boolean north = open(tiles, x, y + 1);
                boolean south = open(tiles, x, y - 1);
                int mask = (east ? EAST : 0) | (west ? WEST : 0) | (north ? NORTH : 0) | (south ? SOUTH : 0);
                // Both adjacent cardinal tiles must be clear for a diagonal.
                if (east && north && open(tiles, x + 1, y + 1)) mask |= NORTH_EAST;
                if (west && south && open(tiles, x - 1, y - 1)) mask |= SOUTH_WEST;
                if (west && north && open(tiles, x - 1, y + 1)) mask |= NORTH_WEST;
                if (east && south && open(tiles, x + 1, y - 1)) mask |= SOUTH_EAST;
                exits[i] = (byte) mask;
            }
        }
        labelRegions();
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
                for (int mask = exits[current] & 15; mask != 0; mask &= mask - 1) {
                    int neighbor = current + offsets[Integer.numberOfTrailingZeros(mask)];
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
        if (from == to) return true;
        for (int mask = exits[from] & 255; mask != 0; mask &= mask - 1)
            if (from + offsets[Integer.numberOfTrailingZeros(mask)] == to) return true;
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
        int horizontal = Integer.signum(dx);
        int vertical = Integer.signum(dy) * width;
        int diagonals = Math.min(Math.abs(dx), Math.abs(dy));
        int straight = Math.abs(dx) > Math.abs(dy) ? horizontal : vertical;
        int diagonalMask = dx > 0 ? (dy > 0 ? NORTH_EAST : SOUTH_EAST) : (dy > 0 ? NORTH_WEST : SOUTH_WEST);
        int straightMask = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? EAST : WEST) : (dy > 0 ? NORTH : SOUTH);
        int current = start;
        for (int i = 0; i < diagonals; i++) {
            if ((exits[current] & diagonalMask) == 0) return -1;
            current += horizontal + vertical;
        }
        while (current != goal) {
            if ((exits[current] & straightMask) == 0) return -1;
            current += straight;
        }
        return start + horizontal + vertical;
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
            if (fieldCount < cache.length) {
                field = new Field(exits.length);
                cache[fieldCount++] = field;
            } else {
                field = cache[0];
                for (Field entry : cache)
                    if (entry.lastUsed < field.lastUsed) field = entry;
                byGoal[field.goal] = null;
            }
            field.goal = goal;
            build(field);
            byGoal[goal] = field;
        }
        field.lastUsed = ++clock;
        return field;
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
                for (int mask = exits[current] & 255; mask != 0; mask &= mask - 1) {
                    int direction = Integer.numberOfTrailingZeros(mask);
                    int neighbor = current + offsets[direction];
                    int cost = distance + (direction < 4 ? STRAIGHT : DIAGONAL);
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
