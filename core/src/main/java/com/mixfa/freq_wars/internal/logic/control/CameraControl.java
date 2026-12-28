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

public class CameraControl extends InputAdapter {
    private static final float WORLD_MAX_X = GameConstants.WORLD_WIDTH * GameConstants.TILE_WIDTH;
    private static final float WORLD_MAX_Y = GameConstants.WORLD_HEIGHT * GameConstants.TILE_HEIGHT;
    private static final float PAN_MARGIN = GameConstants.TILE_WIDTH * 4f;

    private final OrthographicCamera camera;
    private final Vector3 lastMousePos = new Vector3();
    private final Vector3 currMousePos = new Vector3();
    private int panButton = -1;
    private final Vector3 delta = new Vector3();
    private final UIRenderingSystem uiRenderingSystem;

    public CameraControl(OrthographicCamera camera, UIRenderingSystem uiRenderingSystem ) {
        this.camera = camera;
        this.uiRenderingSystem = uiRenderingSystem;
    }

    private void clampPosition() {
        camera.position.x = MathUtils.clamp(camera.position.x, -PAN_MARGIN, WORLD_MAX_X + PAN_MARGIN);
        camera.position.y = MathUtils.clamp(camera.position.y, -PAN_MARGIN, WORLD_MAX_Y + PAN_MARGIN);
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        // Проверяем, не наведены ли мы на окно ImGui (чтобы не зумить карту, когда скроллим текст в консоли)
        if (ImGui.getIO().getWantCaptureMouse()) return false;

        if (uiRenderingSystem.cameraLocked()) return false;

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

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (uiRenderingSystem.cameraLocked()) return false;
        if (isPanButton(button)) {
            if (ImGui.getIO().getWantCaptureMouse()) return false;
            panButton = button;
            lastMousePos.set(screenX, screenY, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == panButton) panButton = -1;
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (uiRenderingSystem.cameraLocked()) return false;
        if (panButton != -1 && Gdx.input.isButtonPressed(panButton)) {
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
