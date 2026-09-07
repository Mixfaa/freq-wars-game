package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.EntryPoint;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SaveRecoverMenu;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MainGameScreen implements GameScreen {
    private final EntryPoint gameInstance;
    private static final ImVec2 buttonSize = new ImVec2(300, 100);
    private SaveRecoverMenu loadGameMenu;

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

        ImGui.textColored(255, 0, 0, 255, "Freq-wars game");
        var availY = ImGui.getContentRegionAvailY();
        float offsetY = (availY - buttonSize.y) * 0.3f;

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

        if (loadGameMenu != null && loadGameMenu.render())
            loadGameMenu = null;
    }

    private void onExit() {
        System.exit(0);
    }

    private void onLoadSave() {
        loadGameMenu = new SaveRecoverMenu(false, gameInstance.gameEngineWrapper().engine().getSystem(SerializationSystem.class), gameInstance::onGameLoaded);
    }

    private void onPlayNewGame() {
        gameInstance.startNewGame();
    }

    @Override
    public void dispose() {

    }
}