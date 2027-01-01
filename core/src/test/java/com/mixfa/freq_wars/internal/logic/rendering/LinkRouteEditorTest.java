package com.mixfa.freq_wars.internal.logic.rendering;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinkRouteEditorTest {
    private static void assertValidOrthogonalTilePath(int[] path, int startX, int startY, int endX, int endY) {
        assertTrue(path.length >= 4 && (path.length & 1) == 0);
        int n = path.length / 2;
        assertEquals(startX, path[0]);
        assertEquals(startY, path[1]);
        assertEquals(endX, path[(n - 1) * 2]);
        assertEquals(endY, path[(n - 1) * 2 + 1]);
        boolean prevHorizontal = false;
        for (int s = 0; s < n - 1; s++) {
            int dx = path[(s + 1) * 2] - path[s * 2];
            int dy = path[(s + 1) * 2 + 1] - path[s * 2 + 1];
            boolean horizontal = dx != 0 && dy == 0;
            boolean vertical = dy != 0 && dx == 0;
            assertTrue(horizontal ^ vertical, "Segment " + s + " must be strictly axis-aligned");
            if (s > 0) {
                assertNotEquals(prevHorizontal, horizontal, "Vertex " + s + " must be a 90-degree turn");
            }
            prevHorizontal = horizontal;
        }
    }

    @Test
    void dragStraightWireCreatesUDetourAndCollapsesBackToStraight() {
        int[] straight = {2, 5, 8, 5};
        int[] bent = LinkRouteEditor.dragSegment(straight, 0, 5, 9);
        assertArrayEquals(new int[]{2, 5, 2, 9, 8, 9, 8, 5}, bent);
        assertValidOrthogonalTilePath(bent, 2, 5, 8, 5);

        int[] slid = LinkRouteEditor.dragSegment(bent, 1, 5, 11);
        assertArrayEquals(new int[]{2, 5, 2, 11, 8, 11, 8, 5}, slid);
        assertValidOrthogonalTilePath(slid, 2, 5, 8, 5);

        int[] collapsed = LinkRouteEditor.dragSegment(bent, 1, 5, 5);
        assertArrayEquals(straight, collapsed);
    }

    @Test
    void dragInteriorSegmentSlidesAndSimplifiesAtEndpoints() {
        int[] zPath = {1, 2, 4, 2, 4, 6, 7, 6};

        int[] moved = LinkRouteEditor.dragSegment(zPath, 1, 6, 4);
        assertArrayEquals(new int[]{1, 2, 6, 2, 6, 6, 7, 6}, moved);
        assertValidOrthogonalTilePath(moved, 1, 2, 7, 6);

        // Dragging onto endX collapses into an L-shape
        int[] lShape = LinkRouteEditor.dragSegment(zPath, 1, 7, 4);
        assertArrayEquals(new int[]{1, 2, 7, 2, 7, 6}, lShape);
        assertValidOrthogonalTilePath(lShape, 1, 2, 7, 6);

        // Dragging past endX creates a clean C-detour
        int[] cDetour = LinkRouteEditor.dragSegment(zPath, 1, 10, 4);
        assertArrayEquals(new int[]{1, 2, 10, 2, 10, 6, 7, 6}, cDetour);
        assertValidOrthogonalTilePath(cDetour, 1, 2, 7, 6);
    }

    @Test
    void dragStartSegmentKeepsStartAnchorPinnedAndCanFlipLShape() {
        int[] lPath = {1, 2, 5, 2, 5, 6};
        int[] stepped = LinkRouteEditor.dragSegment(lPath, 0, 3, 4);
        assertArrayEquals(new int[]{1, 2, 1, 4, 5, 4, 5, 6}, stepped);
        assertValidOrthogonalTilePath(stepped, 1, 2, 5, 6);

        int[] flipped = LinkRouteEditor.dragSegment(lPath, 0, 3, 6);
        assertArrayEquals(new int[]{1, 2, 1, 6, 5, 6}, flipped);
        assertValidOrthogonalTilePath(flipped, 1, 2, 5, 6);
    }

    @Test
    void dragCornerMovesInTwoDimensionsWhilePreservingAnchors() {
        int[] zPath = {1, 2, 4, 2, 4, 6, 7, 6};
        int[] moved = LinkRouteEditor.dragCorner(zPath, 1, 5, 4);
        assertArrayEquals(new int[]{1, 2, 1, 4, 5, 4, 5, 6, 7, 6}, moved);
        assertValidOrthogonalTilePath(moved, 1, 2, 7, 6);

        // Dragging corner onto (1, 6) collapses into clean L-shape
        int[] collapsed = LinkRouteEditor.dragCorner(zPath, 1, 1, 6);
        assertArrayEquals(new int[]{1, 2, 1, 6, 7, 6}, collapsed);
        assertValidOrthogonalTilePath(collapsed, 1, 2, 7, 6);
    }

    @Test
    void splitSegmentInsertsLocalDetourAroundGrabTile() {
        int[] straight = {1, 5, 11, 5};
        int[] jog = LinkRouteEditor.splitSegment(straight, 0, 6, 5, 6, 8);
        assertArrayEquals(new int[]{1, 5, 5, 5, 5, 8, 7, 8, 7, 5, 11, 5}, jog);
        assertValidOrthogonalTilePath(jog, 1, 5, 11, 5);

        // Vertical segment split
        int[] vertical = {4, 2, 4, 10};
        int[] vJog = LinkRouteEditor.splitSegment(vertical, 0, 4, 6, 7, 6);
        assertArrayEquals(new int[]{4, 2, 4, 5, 7, 5, 7, 7, 4, 7, 4, 10}, vJog);
        assertValidOrthogonalTilePath(vJog, 4, 2, 4, 10);
    }

    @Test
    void normalizeEliminatesDuplicatesCollinearRunsAndBacktrackingSpikes() {
        int[] messy = {0, 5, 4, 5, 0, 5, 0, 9, 0, 9, 3, 9, 6, 9};
        int[] clean = LinkRouteEditor.normalize(messy);
        assertArrayEquals(new int[]{0, 5, 0, 9, 6, 9}, clean);
        assertValidOrthogonalTilePath(clean, 0, 5, 6, 9);
    }
}
