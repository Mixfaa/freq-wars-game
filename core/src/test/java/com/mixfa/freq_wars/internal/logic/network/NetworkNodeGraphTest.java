package com.mixfa.freq_wars.internal.logic.network;

import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class NetworkNodeGraphTest {
    private final NetworkNodeGraph graph = new NetworkNodeGraph();

    private void connect(int... ids) {
        for (int i = 1; i < ids.length; i++) graph.onConnected(ids[i - 1], ids[i]);
    }

    private int[] path(int from, int to) {
        return graph.route(from, to).orElseThrow().route();
    }

    @Test
    void directConnectionIsOneWayUnlessBothDirectionsAreAddedAndNeverTargetsOrigin() {
        connect(1, 2);
        assertArrayEquals(new int[]{1, 2}, path(1, 2));
        assertTrue(graph.route(2, 1).isEmpty());
        connect(2, 1);
        assertArrayEquals(new int[]{2, 1}, path(2, 1));
        assertTrue(graph.route(1, 1).isEmpty());
        assertTrue(graph.route(99, 2).isEmpty());
    }

    @Test
    void excludesDeadEndsRegardlessOfNeighborOrder() {
        connect(1, 10, 11, 12, 13);
        connect(1, 20, 21, 22, 23);
        assertArrayEquals(new int[]{1, 10, 11, 12, 13}, path(1, 13));
        assertArrayEquals(new int[]{1, 20, 21, 22, 23}, path(1, 23));
    }

    @Test
    void choosesShortestPathAndBreaksTiesInConnectionOrder() {
        connect(1, 2, 5, 4, 6);
        connect(2, 9, 8);
        connect(2, 3, 4);
        assertArrayEquals(new int[]{1, 2, 5, 4, 6}, path(1, 6));
        connect(1, 7, 6);
        assertArrayEquals(new int[]{1, 7, 6}, path(1, 6));
    }

    @Test
    void unreachableCycleDoesNotAffectNextSearch() {
        connect(1, 2, 3, 1);
        connect(4, 5);
        assertTrue(graph.route(1, 5).isEmpty());
        connect(3, 4);
        assertArrayEquals(new int[]{3, 4, 5}, path(3, 5));
    }

    @Test
    void disconnectingAndReconnectingABridgeUpdatesRoutes() {
        connect(1, 2, 3, 4);
        connect(4, 3, 2, 1);
        graph.onDisconnected(3, 2);
        assertArrayEquals(new int[]{1, 2, 3, 4}, path(1, 4));
        assertTrue(graph.route(4, 1).isEmpty());
        graph.onDisconnected(2, 3);
        assertTrue(graph.route(1, 4).isEmpty());
        connect(3, 2);
        assertArrayEquals(new int[]{4, 3, 2, 1}, path(4, 1));
    }

    @Test
    void removingANodeLeavesOnlyTheAlternatePath() {
        connect(1, 2, 4);
        connect(1, 3, 4);
        graph.onRemoved(2);
        assertTrue(graph.route(2, 4).isEmpty());
        assertTrue(graph.route(1, 2).isEmpty());
        assertArrayEquals(new int[]{1, 3, 4}, path(1, 4));
    }

    @Test
    void longRouteSurvivesSubsequentSearches() {
        var expected = IntStream.rangeClosed(100, 200).toArray();
        connect(expected);
        var first = path(100, 200);
        assertTrue(graph.route(200, 199).isEmpty());
        connect(200, 199);
        assertArrayEquals(new int[]{200, 199}, path(200, 199));
        assertArrayEquals(expected, first);
    }
}
