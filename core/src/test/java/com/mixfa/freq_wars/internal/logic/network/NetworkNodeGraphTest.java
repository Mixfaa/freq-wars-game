package com.mixfa.freq_wars.internal.logic.network;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.RoutingData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class NetworkNodeGraphTest {
    private final Engine engine = new Engine();
    private final NetworkModel network = new NetworkModel(new TokenTable(), new GameEvents());
    private final NetworkNodeGraph graph = new NetworkNodeGraph(network);

    NetworkNodeGraphTest() {
        engine.addSystem(network);
    }

    private StructureControlImpl node(int id) {
        if (network.node(id) != null) return network.node(id);
        var entity = new Entity();
        entity.flags = Flags.setId(Flags.PLAYER_ENTITY, id);
        entity.add(PositionComponent.tile(id, 1, PositionType.STATIC));
        var control = new StructureControlImpl(entity, network, null);
        entity.add(new StructureComponent(StructureType.MINER, control, null));
        engine.addEntity(entity);
        return control;
    }

    private void connect(int... ids) {
        for (int i = 1; i < ids.length; i++)
            NetworkModel.connectNodes(node(ids[i - 1]), node(ids[i]));
    }

    private int[] path(int from, int to) {
        return graph.first(network.node(from), n -> n.id() == to).orElseThrow().route();
    }

    @Test
    void directConnectionWorksInBothDirectionsButNeverTargetsOrigin() {
        connect(1, 2);
        assertArrayEquals(new int[]{1, 2}, path(1, 2));
        assertArrayEquals(new int[]{2, 1}, path(2, 1));
        assertTrue(graph.first(node(1), n -> n.id() == 1).isEmpty());
    }

    @Test
    void excludesDeadEndsRegardlessOfNeighborOrder() {
        connect(1, 10, 11, 12, 13);
        connect(1, 20, 21, 22, 23);
        assertArrayEquals(new int[]{1, 10, 11, 12, 13}, path(1, 13));
        assertArrayEquals(new int[]{1, 20, 21, 22, 23}, path(1, 23));
    }

    @Test
    void visitsEachNodeOnceInHopAndPortOrderEvenWithNestedSearches() {
        connect(1, 2, 5, 4, 6);
        connect(2, 9, 8);
        connect(2, 3, 4);
        var routes = graph.all(node(1), n -> {
            assertArrayEquals(new int[]{4, 6}, path(4, 6));
            return true;
        });
        assertEquals(List.of(2, 5, 9, 3, 4, 8, 6), routes.stream().map(RoutingData::destination).toList());
        assertArrayEquals(new int[]{1, 2, 5, 4, 6}, path(1, 6));
    }

    @Test
    void unreachableCycleDoesNotAffectNextSearch() {
        connect(1, 2, 3, 1);
        connect(4, 5);
        assertTrue(graph.first(node(1), n -> n.id() == 5).isEmpty());
        connect(3, 4);
        assertArrayEquals(new int[]{3, 4, 5}, path(3, 5));
    }

    @Test
    void disconnectingAndReconnectingABridgeUpdatesRoutes() {
        connect(1, 2, 3, 4);
        NetworkModel.disconnectNodes(node(3), node(2));
        assertTrue(graph.first(node(1), n -> n.id() == 4).isEmpty());
        assertTrue(graph.first(node(4), n -> n.id() == 1).isEmpty());
        connect(2, 3);
        assertArrayEquals(new int[]{4, 3, 2, 1}, path(4, 1));
    }

    @Test
    void removingANodeLeavesOnlyTheAlternatePath() {
        connect(1, 2, 4);
        connect(1, 3, 4);
        var removed = node(2);
        engine.removeEntity(removed.entity);
        assertTrue(graph.first(removed, _ -> true).isEmpty());
        assertTrue(graph.first(node(1), n -> n.id() == 2).isEmpty());
        assertArrayEquals(new int[]{1, 3, 4}, path(1, 4));
    }

    @Test
    void longRouteSurvivesSubsequentSearches() {
        var expected = IntStream.rangeClosed(100, 200).toArray();
        connect(expected);
        var first = path(100, 200);
        assertArrayEquals(new int[]{200, 199}, path(200, 199));
        assertArrayEquals(expected, first);
    }
}
