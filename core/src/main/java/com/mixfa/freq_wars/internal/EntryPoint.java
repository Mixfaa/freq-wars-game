package com.mixfa.freq_wars.internal;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mixfa.freq_wars.internal.logic.player.MovementKeys;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.settings.GameSettings;
import com.mixfa.freq_wars.internal.ui.GameScreen;
import com.mixfa.freq_wars.internal.ui.MainGameScreen;
import com.mixfa.freq_wars.internal.ui.PlayGameScreen;
import imgui.ImFont;
import imgui.ImFontConfig;
import imgui.ImGui;
import imgui.extension.imnodes.ImNodes;
import imgui.extension.implot.ImPlot;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public class EntryPoint extends ApplicationAdapter {
    private GameScreen currentScreen;

    private ImFont titleFont;
    private float fontDensity;
    private ImGuiImplGlfw imGuiGlfw;
    private ImGuiImplGl3 imGuiGl3;
    @Setter
    private long windowHandle;

    private GameEngineWrapper gameEngineWrapper;
    private GameSettings gameSettings;
    private EntryPoint instance;

    @Override
    public void create() {
        instance = this;
        ImGui.createContext();
        ImNodes.createContext();
        ImPlot.createContext();
        imGuiGlfw = new ImGuiImplGlfw();
        imGuiGl3 = new ImGuiImplGl3();

        imGuiGlfw.init(windowHandle, true);
        imGuiGl3.init("#version 150");

        updateFonts();
        gameSettings = GameSettings.load();
        gameSettings.apply();

        gameEngineWrapper = new GameEngineWrapper(new MovementKeys(windowHandle));
        gameEngineWrapper.createSystems();

        this.currentScreen = new MainGameScreen(this);
    }

    private void updateFonts() {
        int height = Gdx.graphics.getHeight();
        if (height <= 0) return;
        float density = Math.max(1f, (float) Gdx.graphics.getBackBufferHeight() / height);
        if (Math.abs(fontDensity - density) < .01f) return;
        if (fontDensity > 0) imGuiGl3.destroyFontsTexture();
        titleFont = loadFonts(Gdx.files.internal("fonts/ibm-plex/IBM_Plex_Mono"), density);
        fontDensity = density;
    }

    static ImFont loadFonts(FileHandle fonts, float density) {
        var atlas = ImGui.getIO().getFonts();
        atlas.clear();
        var config = new ImFontConfig();
        try {
            config.setRasterizerDensity(density);
            config.setOversampleH(2);
            config.setOversampleV(2);
            var ranges = atlas.getGlyphRangesCyrillic();
            atlas.addFontFromMemoryTTF(fonts.child("IBMPlexMono-Regular.ttf").readBytes(), 18, config, ranges);
            config.setMergeMode(true);
            atlas.addFontFromMemoryTTF(fonts.parent().parent().child("resources.ttf").readBytes(), 18, config,
                    new short[]{(short) 0xE000, (short) 0xE021, 0});
            config.setMergeMode(false);
            var title = atlas.addFontFromMemoryTTF(fonts.child("IBMPlexMono-SemiBold.ttf").readBytes(), 32, config, ranges);
            if (!atlas.build()) throw new IllegalStateException("Could not build IBM Plex Mono font atlas");
            return title;
        } finally {
            config.destroy();
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width > 0 && height > 0) {
            var camera = gameEngineWrapper.camera();
            camera.viewportWidth = width;
            camera.viewportHeight = height;
            camera.update();
        }
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);
        imGuiGlfw.newFrame();
        updateFonts();
        imGuiGl3.newFrame();
        ImGui.newFrame();
        EscapeKeyInput.beginFrame();

        var deltaTime = Gdx.graphics.getDeltaTime();
        currentScreen.render(deltaTime);

        gameEngineWrapper.notifications().update(deltaTime);
        gameEngineWrapper.errors().update(deltaTime);

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }

    @Override
    public void dispose() {
        currentScreen.dispose();

        gameEngineWrapper.dispose();
        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImNodes.destroyContext();
        ImPlot.destroyContext();
        ImGui.destroyContext();
    }

    public void startNewGame() {
        currentScreen.dispose();

        currentScreen = new PlayGameScreen(gameEngineWrapper, gameSettings);
        gameEngineWrapper.createNewGame();
    }

    public void onGameLoaded() {
        gameEngineWrapper.resetClock();
        currentScreen.dispose();
        currentScreen = new PlayGameScreen(gameEngineWrapper, gameSettings);
    }
}
