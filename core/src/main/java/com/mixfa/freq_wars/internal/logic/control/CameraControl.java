package com.mixfa.freq_wars.internal.logic.control;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;
import imgui.ImGui;

public class CameraControl extends InputAdapter {
    private final OrthographicCamera camera;
    private final Vector3 lastMousePos = new Vector3();
    private final Vector3 currMousePos = new Vector3();
    private boolean panning;
    private final Vector3 delta = new Vector3();
    private final UIRenderingSystem uiRenderingSystem;

    public CameraControl(OrthographicCamera camera, UIRenderingSystem uiRenderingSystem ) {
        this.camera = camera;
        this.uiRenderingSystem = uiRenderingSystem;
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
        lastMousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.update();
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (uiRenderingSystem.cameraLocked()) return false;
        if (button == Input.Buttons.RIGHT) {
            panning = !ImGui.getIO().getWantCaptureMouse();
            if (!panning) return false;
            lastMousePos.set(screenX, screenY, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) panning = false;
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (uiRenderingSystem.cameraLocked()) return false;
        if (panning && Gdx.input.isButtonPressed(Input.Buttons.RIGHT)) {
            currMousePos.set(screenX, screenY, 0);

            // Вычисляем разницу между текущим и прошлым положением мыши
            // Умножаем на zoom, чтобы скорость движения была адекватной при любом отдалении
            delta.set(lastMousePos).sub(currMousePos).scl(camera.zoom);

            camera.position.add(delta.x, -delta.y, 0);
            lastMousePos.set(currMousePos);
            return true;
        }
        return false;
    }
}
