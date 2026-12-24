package com.mixfa.freq_wars.internal.logic.network;

import com.mixfa.freq_wars.api.model.RoutingData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetworkGraphTest {
    @Test
    void routeRejectsLoopsAndProtectsItsHops() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingData(new int[0]));
        assertThrows(IllegalArgumentException.class, () -> new RoutingData(new int[]{1, 2, 1}));
        int[] ids = {1, 2, 3};
        var route = new RoutingData(ids);
        ids[1] = 4;
        route.route()[1] = 5;
        assertEquals(2, route.findNext(1).orElseThrow());
        assertEquals(3, route.findNext(2).orElseThrow());
        assertTrue(route.findNext(3).isEmpty());
        assertTrue(route.findNext(4).isEmpty());
    }
}
