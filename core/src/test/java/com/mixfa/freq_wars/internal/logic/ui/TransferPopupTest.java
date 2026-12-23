package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferPopupTest {
    @Test
    void popupTouchesStructureAndStaysOnScreenAtEdges() {
        var bounds = new Rectangle();
        TransferPopup.place(bounds, 0, 32, 0, 32, 1280, 720);
        assertEquals(32, bounds.x);
        assertEquals(0, bounds.y);
        TransferPopup.place(bounds, 1248, 1280, 688, 720, 1280, 720);
        assertEquals(1248, bounds.x + bounds.width);
        assertEquals(720, bounds.y + bounds.height);
    }

    @Test
    void narrowDisplayUsesVerticalSpaceWithoutCoveringStructure() {
        var bounds = new Rectangle();
        TransferPopup.place(bounds, 384, 416, 160, 192, 800, 600);
        assertEquals(192, bounds.y);
        assertTrue(bounds.contains(400, 193));
        TransferPopup.place(bounds, 384, 416, 420, 452, 800, 600);
        assertEquals(420, bounds.y + bounds.height);
        assertFalse(bounds.contains(400, 436));
    }
}
