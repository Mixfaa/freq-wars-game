package com.mixfa.freq_wars.internal.logic.navigation;

import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class NavigationGridTest {
    @Test
    void checksCornersAndDisconnectedIslands() {
        var tiles = open(3);
        var grid = new NavigationGrid(tiles);
        assertEquals(28, grid.cost(0, 8));
        tiles[1][0] = WorldMapTile.obstacle();
        grid = new NavigationGrid(tiles);
        assertFalse(grid.canStep(0, 4));
        assertEquals(34, grid.cost(0, 8));
        tiles[0][1] = WorldMapTile.obstacle();
        grid = new NavigationGrid(tiles);
        assertEquals(-1, grid.nextTile(0, 8));
        assertFalse(grid.reachable(0, 1));
        assertEquals(-1, grid.nextTile(-1, 1));
        assertEquals(0, grid.cachedFields());
    }

    @Test
    void matchesReferenceDijkstraAndEveryStepDescendsAfterEviction() {
        int side = 17;
        var tiles = open(side);
        var random = new Random(827);
        for (var column : tiles)
            for (int y = 0; y < side; y++)
                if (random.nextFloat() < 0.2f) column[y] = WorldMapTile.obstacle();
        var grid = new NavigationGrid(tiles);
        var routes = new NavigationGrid(tiles);
        for (int goal = 0; goal < side * side; goal++) {
            if (tiles[goal % side][goal / side].isObstacle()) continue;
            int[] expected = reference(tiles, goal);
            routes.beginTick();
            for (int start = 0; start < expected.length; start++) {
                assertEquals(expected[start], grid.cost(start, goal));
                int next = routes.requestStep(start, goal);
                if (expected[start] == -1) assertEquals(-1, next);
                else if (start == goal) assertEquals(goal, next);
                else {
                    int dx = Math.abs(start % side - next % side);
                    int dy = Math.abs(start / side - next / side);
                    assertTrue(dx <= 1 && dy <= 1);
                    assertEquals(expected[start], expected[next] + (dx + dy == 2 ? 14 : 10));
                }
            }
        }
        assertEquals(64, grid.cachedFields());
    }

    @Test
    void sharesFieldsAndServicesDeferredGoalsBeforeNewOnes() {
        var tiles = open(9);
        tiles[1][0] = WorldMapTile.obstacle();
        var grid = new NavigationGrid(tiles);
        grid.beginTick();
        assertEquals(9, grid.requestStep(0, 72)); // Clear route needs no field.
        assertEquals(0, grid.cachedFields());
        for (int i = 0; i < 100; i++) assertEquals(9, grid.requestStep(0, 4));
        assertEquals(1, grid.cachedFields());
        assertEquals(9, grid.requestStep(0, 5));
        assertEquals(NavigationGrid.PENDING, grid.requestStep(0, 6));
        assertEquals(NavigationGrid.PENDING, grid.requestStep(0, 7));
        grid.beginTick();
        assertEquals(9, grid.requestStep(0, 6));
        assertEquals(9, grid.requestStep(0, 7));
        assertEquals(NavigationGrid.PENDING, grid.requestStep(0, 8));
        assertEquals(4, grid.cachedFields());
    }

    private static WorldMapTile[][] open(int size) {
        var map = new WorldMapTile[size][size];
        for (var column : map) Arrays.fill(column, WorldMapTile.empty());
        return map;
    }

    private record Visit(int tile, int cost) {}

    private static int[] reference(WorldMapTile[][] tiles, int goal) {
        int n = tiles.length;
        int[] cost = new int[n * n];
        Arrays.fill(cost, -1);
        cost[goal] = 0;
        var queue = new PriorityQueue<>(Comparator.comparingInt(Visit::cost));
        queue.add(new Visit(goal, 0));
        while (!queue.isEmpty()) {
            var current = queue.remove();
            int x = current.tile % n, y = current.tile / n;
            for (int i = Math.max(0, x - 1); i <= Math.min(n - 1, x + 1); i++) {
                for (int j = Math.max(0, y - 1); j <= Math.min(n - 1, y + 1); j++) {
                    if (tiles[i][j].isObstacle() || tiles[x][j].isObstacle() || tiles[i][y].isObstacle()) continue;
                    int next = j * n + i;
                    int candidate = current.cost + (i == x || j == y ? 10 : 14);
                    if (cost[next] != -1 && cost[next] <= candidate) continue;
                    cost[next] = candidate;
                    queue.add(new Visit(next, candidate));
                }
            }
        }
        return cost;
    }
}
