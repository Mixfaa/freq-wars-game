package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.EntryPoint;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SaveRecoverMenu;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MainGameScreen implements GameScreen {
    private final EntryPoint gameInstance;
    private static final ImVec2 buttonSize = new ImVec2(244, 46);
    private SaveRecoverMenu loadGameMenu;

    private static void setupButton() {
        var availX = ImGui.getContentRegionAvailX();
        float offsetX = (availX - buttonSize.x) * 0.5f;

        if (offsetX > 0.f)
            ImGui.setCursorPosX(ImGui.getCursorPosX() + offsetX);
    }

    @Override
    public void render(float deltaTime) {
        var atlas = gameInstance.gameEngineWrapper().engine().getSystem(AtlasManagerSystem.class);
        var backdrop = atlas.findRegion("outpost").getTexture();
        float x = Gdx.graphics.getWidth() / 2f;
        float y = Gdx.graphics.getHeight() / 2f;
        float scale = Math.max(x / backdrop.getWidth(), y / backdrop.getHeight());
        float w = backdrop.getWidth() * scale, h = backdrop.getHeight() * scale;
        ImGui.getBackgroundDrawList().addImage(backdrop.getTextureObjectHandle(), x-w, y-h, x+w, y+h);
        ImGui.setNextWindowPos(x, y, 0, .5f, .5f);
        ImGui.setNextWindowSize(284, 256);
        ImGui.begin("Main Game Screen", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.NoMove);
        ImGui.dummy(0, 5);
        ImGui.pushFont(gameInstance.titleFont(), 32);
        ImGui.setCursorPosX((284 - ImGui.calcTextSizeX("FREQ WARS")) / 2);
        ImGui.textColored(255, 186, 73, 255, "FREQ WARS");
        ImGui.popFont();
        ImGui.spacing();
        ImGui.separator();
        ImGui.spacing();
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