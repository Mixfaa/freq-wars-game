package com.mixfa.freq_wars.internal;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mixfa.freq_wars.internal.logic.ui.ErrorDisplay;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.ui.GameScreen;
import com.mixfa.freq_wars.internal.ui.MainGameScreen;
import com.mixfa.freq_wars.internal.ui.PlayGameScreen;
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

    private ImGuiImplGlfw imGuiGlfw;
    private ImGuiImplGl3 imGuiGl3;
    @Setter
    private long windowHandle;

    private GameEngineWrapper gameEngineWrapper;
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

        var io = ImGui.getIO();
        var fonts = io.getFonts();
        boolean fontLoaded = false;
        var fontPaths = java.util.List.of("C:\\Windows\\Fonts\\segoeui.ttf", "C:\\Windows\\Fonts\\arial.ttf");
        for (var path : fontPaths) {
            if (new java.io.File(path).exists()) {
                fonts.addFontFromFileTTF(path, 18.0f, new imgui.ImFontConfig(), fonts.getGlyphRangesCyrillic());
                fontLoaded = true;
                break;
            }
        }
        if (!fontLoaded) {
            fonts.addFontDefault().setLegacySize(18.f);
        }
        fonts.build();
        ImGui.getStyle().setFrameRounding(6f);

        gameEngineWrapper = new GameEngineWrapper();
        gameEngineWrapper.createSystems();

        this.currentScreen = new MainGameScreen(this);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();

        var deltaTime = Gdx.graphics.getDeltaTime();
        currentScreen.render(deltaTime);

        NotificationDisplay.instance.update(deltaTime);
        ErrorDisplay.instance.update(deltaTime);

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }

    @Override
    public void dispose() {
        currentScreen.dispose();

        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImNodes.destroyContext();
        ImPlot.destroyContext();
        ImGui.destroyContext();
    }

    public void startNewGame() {
        currentScreen.dispose();

        currentScreen = new PlayGameScreen(gameEngineWrapper);
        gameEngineWrapper.createNewGame();
    }

    public void onGameLoaded() {
        currentScreen.dispose();
        currentScreen = new PlayGameScreen(gameEngineWrapper);
    }
}