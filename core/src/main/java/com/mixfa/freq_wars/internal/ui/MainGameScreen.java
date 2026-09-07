package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.GameInstance;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MainGameScreen implements GameScreen {
    private final GameInstance gameInstance;
    private static final ImVec2 buttonSize = new ImVec2(300, 100);

    private static void setupButton() {
        var availX = ImGui.getContentRegionAvailX();
        float offsetX = (availX - buttonSize.x) * 0.5f;

        if (offsetX > 0.f)
            ImGui.setCursorPosX(ImGui.getCursorPosX() + offsetX);

    }

    @Override
    public void render(float deltaTime) {


        ImGui.setNextWindowSize(
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );
        ImGui.setNextWindowPos(0, 0);
        ImGui.begin("Main Game Screen", ImGuiWindowFlags.NoDecoration);

        var availY = ImGui.getContentRegionAvailY();
        float offsetY = (availY - buttonSize.y)  * 0.2f;

        if (offsetY > 0.f)
            ImGui.setCursorPosY(ImGui.getCursorPosY() + offsetY);
        setupButton();
        if (ImGui.button("Play new game", buttonSize))
            onPlayNewGame();
        setupButton();
        if (ImGui.button("Load save", buttonSize))
            onLoadSave();
        setupButton();
        if (ImGui.button("Exit", buttonSize))
            onExit();

        ImGui.end();


    }

    private void onExit() {

    }

    private void onLoadSave() {
    }

    private void onPlayNewGame() {
        gameInstance.startNewGame();
    }

    @Override
    public void dispose() {

    }
}