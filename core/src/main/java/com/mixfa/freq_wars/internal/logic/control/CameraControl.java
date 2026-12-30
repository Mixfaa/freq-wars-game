package com.mixfa.freq_wars.internal.logic.control;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;
import imgui.ImGui;

import java.util.function.BooleanSupplier;
import java.util.function.IntPredicate;

public class CameraControl extends InputAdapter {
    interface ContextMenuOpener {
        boolean openAt(int screenX, int screenY);
    }

    private static final float WORLD_MAX_X = GameConstants.WORLD_WIDTH * GameConstants.TILE_WIDTH;
    private static final float WORLD_MAX_Y = GameConstants.WORLD_HEIGHT * GameConstants.TILE_HEIGHT;
    private static final float PAN_MARGIN = GameConstants.TILE_WIDTH * 4f;
    static final float RIGHT_DRAG_THRESHOLD = 6f;
    private static final float RIGHT_DRAG_THRESHOLD_SQ = RIGHT_DRAG_THRESHOLD * RIGHT_DRAG_THRESHOLD;

    private final OrthographicCamera camera;
    private final Vector3 lastMousePos = new Vector3();
    private final Vector3 currMousePos = new Vector3();
    private int panButton = -1;
    private boolean rightClickPending;
    private boolean rightDragged;
    private int rightPressX;
    private int rightPressY;
    private final Vector3 delta = new Vector3();
    private final BooleanSupplier cameraLocked;
    private final BooleanSupplier canOpenContextMenu;
    private final ContextMenuOpener contextMenuOpener;
    private final BooleanSupplier wantCaptureMouse;
    private final IntPredicate buttonPressed;

    public CameraControl(OrthographicCamera camera, UIRenderingSystem uiRenderingSystem) {
        this(
            camera,
            uiRenderingSystem::cameraLocked,
            uiRenderingSystem::canOpenContextMenu,
            uiRenderingSystem::openContextMenuAt,
            () -> ImGui.getIO().getWantCaptureMouse(),
            button -> Gdx.input.isButtonPressed(button)
        );
    }

    CameraControl(OrthographicCamera camera,
                  BooleanSupplier cameraLocked,
                  BooleanSupplier canOpenContextMenu,
                  ContextMenuOpener contextMenuOpener,
                  BooleanSupplier wantCaptureMouse,
                  IntPredicate buttonPressed) {
        this.camera = camera;
        this.cameraLocked = cameraLocked;
        this.canOpenContextMenu = canOpenContextMenu;
        this.contextMenuOpener = contextMenuOpener;
        this.wantCaptureMouse = wantCaptureMouse;
        this.buttonPressed = buttonPressed;
    }

    private void clampPosition() {
        camera.position.x = MathUtils.clamp(camera.position.x, -PAN_MARGIN, WORLD_MAX_X + PAN_MARGIN);
        camera.position.y = MathUtils.clamp(camera.position.y, -PAN_MARGIN, WORLD_MAX_Y + PAN_MARGIN);
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        // Проверяем, не наведены ли мы на окно ImGui (чтобы не зумить карту, когда скроллим текст в консоли)
        if (wantCaptureMouse.getAsBoolean()) return false;

        if (cameraLocked.getAsBoolean()) return false;

        camera.unproject(lastMousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        float zoomSpeed = 0.1f;
        camera.zoom += amountY * zoomSpeed;

        // Ограничиваем зум, чтобы не уйти в бесконечность или инверсию
        camera.zoom = MathUtils.clamp(camera.zoom, 0.5f, 5.0f);
        camera.update();
        camera.unproject(currMousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        camera.position.add(lastMousePos.sub(currMousePos));
        clampPosition();
        lastMousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.update();
        return true;
    }

    private static boolean isPanButton(int button) {
        return button == Input.Buttons.RIGHT || button == Input.Buttons.MIDDLE;
    }

    private boolean exceededRightDragThreshold(int screenX, int screenY) {
        float dx = screenX - rightPressX;
        float dy = screenY - rightPressY;
        return dx * dx + dy * dy > RIGHT_DRAG_THRESHOLD_SQ;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            if (wantCaptureMouse.getAsBoolean()) return false;
            boolean unlocked = !cameraLocked.getAsBoolean();
            if (!unlocked && !canOpenContextMenu.getAsBoolean()) return false;
            rightClickPending = true;
            rightDragged = false;
            rightPressX = screenX;
            rightPressY = screenY;
            if (unlocked) {
                panButton = button;
                lastMousePos.set(screenX, screenY, 0);
            }
            return true;
        }
        if (cameraLocked.getAsBoolean()) return false;
        if (isPanButton(button)) {
            if (wantCaptureMouse.getAsBoolean()) return false;
            panButton = button;
            lastMousePos.set(screenX, screenY, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == panButton) panButton = -1;
        if (button == Input.Buttons.RIGHT && rightClickPending) {
            boolean wasDragged = rightDragged || exceededRightDragThreshold(screenX, screenY);
            rightClickPending = false;
            rightDragged = false;
            if (!wasDragged && canOpenContextMenu.getAsBoolean()) {
                return contextMenuOpener.openAt(screenX, screenY);
            }
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (rightClickPending && !rightDragged && exceededRightDragThreshold(screenX, screenY)) {
            rightDragged = true;
        }
        if (cameraLocked.getAsBoolean()) return false;
        if (panButton != -1 && buttonPressed.test(panButton)) {
            if (panButton == Input.Buttons.RIGHT && !rightDragged) return true;
            currMousePos.set(screenX, screenY, 0);

            delta.set(lastMousePos).sub(currMousePos).scl(camera.zoom);

            camera.position.add(delta.x, -delta.y, 0);
            clampPosition();
            lastMousePos.set(currMousePos);
            return true;
        }
        return false;
    }
}
