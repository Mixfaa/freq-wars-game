package com.mixfa.freq_wars.internal.logic.rendering;

import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.LinkRoutes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinkPathTest {
    private static void assertCellCenter(float wx, float wy) {
        assertEquals(GameConstants.TILE_WIDTH_HALF, Math.floorMod(Math.round(wx), GameConstants.TILE_WIDTH),
                "x=" + wx + " is not a cell center");
        assertEquals(GameConstants.TILE_HEIGHT_HALF, Math.floorMod(Math.round(wy), GameConstants.TILE_HEIGHT),
                "y=" + wy + " is not a cell center");
    }

    private static void assertOrthogonal90DegreesAtCellCenters(LinkPath path) {
        int n = path.pointCount();
        assertTrue(n >= 2);
        for (int i = 0; i < n; i++) {
            assertCellCenter(path.x(i), path.y(i));
        }
        boolean prevHorizontal = false;
        for (int s = 0; s < n - 1; s++) {
            float dx = path.x(s + 1) - path.x(s);
            float dy = path.y(s + 1) - path.y(s);
            boolean horizontal = dx != 0f && dy == 0f;
            boolean vertical = dy != 0f && dx == 0f;
            assertTrue(horizontal ^ vertical, "Segment " + s + " must be strictly horizontal or vertical");
            if (s > 0) {
                assertNotEquals(prevHorizontal, horizontal, "Bend " + s + " must be a 90-degree turn");
            }
            prevHorizontal = horizontal;
        }
    }

    @Test
    void straightHorizontalAndVerticalLinksHaveNoBends() {
        var path = new LinkPath();
        assertTrue(path.route(PositionComponent.tile(2, 5, PositionType.STATIC),
                PositionComponent.tile(7, 5, PositionType.STATIC)));
        assertEquals(2, path.pointCount());
        assertEquals(5 * GameConstants.TILE_WIDTH, path.totalLength());
        assertOrthogonal90DegreesAtCellCenters(path);

        assertTrue(path.route(PositionComponent.tile(4, 9, PositionType.STATIC),
                PositionComponent.tile(4, 2, PositionType.STATIC)));
        assertEquals(2, path.pointCount());
        assertEquals(7 * GameConstants.TILE_HEIGHT, path.totalLength());
        assertOrthogonal90DegreesAtCellCenters(path);
    }

    @Test
    void diagonalLinksBendOnlyAt90DegreesOnCellCenters() {
        var path = new LinkPath();
        int[][] pairs = {
                {0, 0, 4, 2},
                {0, 0, 2, 4},
                {3, 7, 1, 2},
                {5, 5, 7, 6},
                {5, 5, 6, 7},
                {5, 5, 6, 6},
                {10, 3, 4, 9}
        };
        for (int[] p : pairs) {
            assertTrue(path.routeTiles(p[0], p[1], p[2], p[3]));
            assertOrthogonal90DegreesAtCellCenters(path);
            float expectedLength = Math.abs(p[2] - p[0]) * GameConstants.TILE_WIDTH
                    + Math.abs(p[3] - p[1]) * GameConstants.TILE_HEIGHT;
            assertEquals(expectedLength, path.totalLength(), 1e-4f);
        }
    }

    @Test
    void routingIsStrictlySymmetricInBothDirections() {
        var forward = new LinkPath();
        var reverse = new LinkPath();
        PositionComponent[][] pairs = {
                {PositionComponent.tile(1, 2, PositionType.STATIC), PositionComponent.tile(6, 5, PositionType.STATIC)},
                {PositionComponent.tile(8, 1, PositionType.STATIC), PositionComponent.tile(3, 7, PositionType.STATIC)},
                {PositionComponent.tile(2, 2, 2, 2, PositionType.STATIC), PositionComponent.tile(7, 4, PositionType.STATIC)},
                {PositionComponent.tile(2, 2, 2, 2, PositionType.STATIC), PositionComponent.tile(2, 8, 2, 2, PositionType.STATIC)},
                {PositionComponent.tile(1, 1, 3, 3, PositionType.STATIC), PositionComponent.tile(7, 5, PositionType.STATIC)}
        };
        for (var pair : pairs) {
            assertTrue(forward.route(pair[0], pair[1]));
            assertTrue(reverse.route(pair[1], pair[0]));
            assertOrthogonal90DegreesAtCellCenters(forward);
            assertOrthogonal90DegreesAtCellCenters(reverse);
            assertEquals(forward.pointCount(), reverse.pointCount());
            assertEquals(forward.totalLength(), reverse.totalLength(), 1e-4f);
            int n = forward.pointCount();
            for (int i = 0; i < n; i++) {
                assertEquals(forward.x(i), reverse.x(n - 1 - i), 1e-4f);
                assertEquals(forward.y(i), reverse.y(n - 1 - i), 1e-4f);
            }
        }
    }

    @Test
    void evenSizedStructuresSnapToAlignedCellCenters() {
        var path = new LinkPath();
        var miner2x2 = PositionComponent.tile(4, 4, 2, 2, PositionType.STATIC);
        // Directly above right column (x=5) -> straight vertical line with zero bends
        assertTrue(path.route(miner2x2, PositionComponent.tile(5, 9, PositionType.STATIC)));
        assertEquals(2, path.pointCount());
        assertOrthogonal90DegreesAtCellCenters(path);
        // Directly above left column (x=4) -> straight vertical line with zero bends
        assertTrue(path.route(miner2x2, PositionComponent.tile(4, 9, PositionType.STATIC)));
        assertEquals(2, path.pointCount());
        assertOrthogonal90DegreesAtCellCenters(path);
    }

    @Test
    void offsetPolylineMaintainsExactParallelDistanceAroundCorners() {
        var path = new LinkPath();
        assertTrue(path.routeTiles(1, 1, 5, 4));
        float offset = 1.5f;
        float[] ox = new float[LinkPath.MAX_POINTS];
        float[] oy = new float[LinkPath.MAX_POINTS];
        path.offsetPolyline(offset, ox, oy);
        int n = path.pointCount();
        for (int s = 0; s < n - 1; s++) {
            float dx = path.x(s + 1) - path.x(s);
            float dy = path.y(s + 1) - path.y(s);
            if (dx != 0f) {
                assertEquals(oy[s], oy[s + 1], 1e-4f);
                float expectedY = path.y(s) + Math.signum(dx) * offset;
                assertEquals(expectedY, oy[s], 1e-4f);
            } else {
                assertEquals(ox[s], ox[s + 1], 1e-4f);
                float expectedX = path.x(s) - Math.signum(dy) * offset;
                assertEquals(expectedX, ox[s], 1e-4f);
            }
        }
    }

    @Test
    void sampleAtTracksSegmentsAndExactAxisAngles() {
        var path = new LinkPath();
        // (0,0) -> (2,0) -> (2,2) -> (4,2), each segment 64px, total 192px
        assertTrue(path.routeTiles(0, 0, 4, 2));
        var sample = new LinkPath.Sample();

        path.sampleAt(32f, sample);
        assertEquals(48f, sample.x, 1e-4f);
        assertEquals(16f, sample.y, 1e-4f);
        assertEquals(0f, sample.angle, 1e-4f);

        path.sampleAt(96f, sample);
        assertEquals(80f, sample.x, 1e-4f);
        assertEquals(48f, sample.y, 1e-4f);
        assertEquals(90f, sample.angle, 1e-4f);

        path.sampleAt(160f, sample);
        assertEquals(112f, sample.x, 1e-4f);
        assertEquals(80f, sample.y, 1e-4f);
        assertEquals(0f, sample.angle, 1e-4f);
    }

    @Test
    void customRoutesAreSymmetricAcrossDirectionsAndFallbackWhenInvalid() {
        var routes = new LinkRoutes();
        var a = PositionComponent.tile(1, 2, PositionType.STATIC);
        var b = PositionComponent.tile(7, 5, PositionType.STATIC);
        // Custom multi-bend route from minId=3 to maxId=9: (1,2) -> (1,7) -> (4,7) -> (4,5) -> (7,5)
        routes.set(3, 9, new int[]{1, 7, 4, 7, 4, 5});

        var forward = new LinkPath();
        var reverse = new LinkPath();
        assertTrue(forward.route(3, a, 9, b, routes));
        assertTrue(reverse.route(9, b, 3, a, routes));
        assertOrthogonal90DegreesAtCellCenters(forward);
        assertOrthogonal90DegreesAtCellCenters(reverse);
        assertEquals(5, forward.pointCount());
        assertEquals(5, reverse.pointCount());
        for (int i = 0; i < 5; i++) {
            assertEquals(forward.x(i), reverse.x(4 - i), 1e-4f);
            assertEquals(forward.y(i), reverse.y(4 - i), 1e-4f);
        }

        // Invalid diagonal custom bend falls back to default valid orthogonal route
        routes.set(3, 9, new int[]{3, 4});
        assertTrue(forward.route(3, a, 9, b, routes));
        assertOrthogonal90DegreesAtCellCenters(forward);
        assertEquals(4, forward.pointCount());
    }
}
