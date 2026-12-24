package com.mixfa.freq_wars.internal.logic.network;

import com.mixfa.freq_wars.internal.utils.NetworkNodeGraph;
import org.junit.jupiter.api.Test;

public class NetworkGraphTest {

    @Test
    public void testGraph() {
        var networkGraph = new NetworkNodeGraph();

        record Connection(int from, int to) {
        }

        var connections = new Connection[]{
            new Connection(1, 2),
            new Connection(2, 5),
            new Connection(2, 9),
            new Connection(2, 3),
            new Connection(3, 4),
            new Connection(5, 4),
            new Connection(4, 6),
            new Connection(9, 8),
        };
        for (Connection connection : connections) {
            networkGraph.onConnected(connection.from, connection.to);
        }
        var node = networkGraph.findNode(1).get();
        System.out.println(networkGraph.route(node, 6));




    }
}
