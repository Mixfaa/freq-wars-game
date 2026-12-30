package com.mixfa.freq_wars.internal.logic.control;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class CameraControlTest {
    @Test
    void rightClickWithoutDragOpensContextMenuAndDoesNotPan() {
        var camera = new OrthographicCamera();
        camera.position.set(500, 500, 0);
        var opened = new ArrayList<int[]>();
        var control = new CameraControl(
            camera,
            () -> false,
            () -> true,
            (x, y) -> {
                opened.add(new int[]{x, y});
                return true;
            },
            () -> false,
            button -> button == Input.Buttons.RIGHT
        );

        assertTrue(control.touchDown(200, 150, 0, Input.Buttons.RIGHT));
        assertTrue(control.touchDragged(202, 152, 0));
        assertTrue(control.touchUp(202, 152, 0, Input.Buttons.RIGHT));

        assertEquals(500f, camera.position.x, 0.001f);
        assertEquals(500f, camera.position.y, 0.001f);
        assertEquals(1, opened.size());
        assertArrayEquals(new int[]{202, 152}, opened.getFirst());
    }

    @Test
    void rightDragBeyondThresholdPansCameraAndDoesNotOpenContextMenu() {
        var camera = new OrthographicCamera();
        camera.position.set(500, 500, 0);
        var opened = new ArrayList<int[]>();
        var control = new CameraControl(
            camera,
            () -> false,
            () -> true,
            (x, y) -> {
                opened.add(new int[]{x, y});
                return true;
            },
            () -> false,
            button -> button == Input.Buttons.RIGHT
        );

        assertTrue(control.touchDown(200, 150, 0, Input.Buttons.RIGHT));
        assertTrue(control.touchDragged(230, 170, 0));
        assertFalse(control.touchUp(230, 170, 0, Input.Buttons.RIGHT));

        assertEquals(470f, camera.position.x, 0.001f);
        assertEquals(520f, camera.position.y, 0.001f);
        assertTrue(opened.isEmpty());
    }

    @Test
    void rightClickWhilePaletteOpenReopensContextMenuWithoutPanning() {
        var camera = new OrthographicCamera();
        camera.position.set(500, 500, 0);
        var opened = new ArrayList<int[]>();
        var control = new CameraControl(
            camera,
            () -> true,
            () -> true,
            (x, y) -> {
                opened.add(new int[]{x, y});
                return true;
            },
            () -> false,
            button -> button == Input.Buttons.RIGHT
        );

        assertTrue(control.touchDown(320, 240, 0, Input.Buttons.RIGHT));
        assertTrue(control.touchUp(320, 240, 0, Input.Buttons.RIGHT));

        assertEquals(500f, camera.position.x, 0.001f);
        assertEquals(500f, camera.position.y, 0.001f);
        assertEquals(1, opened.size());
        assertArrayEquals(new int[]{320, 240}, opened.getFirst());
    }

    @Test
    void rightClickIgnoredWhenImGuiCapturesMouseOrMenuBlocked() {
        var camera = new OrthographicCamera();
        var opened = new ArrayList<int[]>();
        var wantCapture = new AtomicBoolean(true);
        var canOpen = new AtomicBoolean(true);
        var control = new CameraControl(
            camera,
            () -> false,
            canOpen::get,
            (x, y) -> {
                opened.add(new int[]{x, y});
                return true;
            },
            wantCapture::get,
            button -> button == Input.Buttons.RIGHT
        );

        assertFalse(control.touchDown(100, 100, 0, Input.Buttons.RIGHT));
        assertFalse(control.touchUp(100, 100, 0, Input.Buttons.RIGHT));
        assertTrue(opened.isEmpty());

        wantCapture.set(false);
        canOpen.set(false);
        assertTrue(control.touchDown(100, 100, 0, Input.Buttons.RIGHT));
        assertFalse(control.touchUp(100, 100, 0, Input.Buttons.RIGHT));
        assertTrue(opened.isEmpty());
    }

    @Test
    void middleDragPansImmediatelyWithoutOpeningContextMenu() {
        var camera = new OrthographicCamera();
        camera.position.set(500, 500, 0);
        var opened = new ArrayList<int[]>();
        var control = new CameraControl(
            camera,
            () -> false,
            () -> true,
            (x, y) -> {
                opened.add(new int[]{x, y});
                return true;
            },
            () -> false,
            button -> button == Input.Buttons.MIDDLE
        );

        assertTrue(control.touchDown(200, 150, 0, Input.Buttons.MIDDLE));
        assertTrue(control.touchDragged(203, 150, 0));
        assertFalse(control.touchUp(203, 150, 0, Input.Buttons.MIDDLE));

        assertEquals(497f, camera.position.x, 0.001f);
        assertEquals(500f, camera.position.y, 0.001f);
        assertTrue(opened.isEmpty());
    }
}
