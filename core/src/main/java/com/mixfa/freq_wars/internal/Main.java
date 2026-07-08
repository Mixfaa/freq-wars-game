package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.internal.logic.input.CameraControl;
import com.mixfa.freq_wars.internal.logic.model.GameImpl;
import com.mixfa.freq_wars.internal.logic.model.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.system.*;
import imgui.ImGui;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import lombok.Setter;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Main extends ApplicationAdapter {
    private ImGuiImplGlfw imGuiGlfw;
    private ImGuiImplGl3 imGuiGl3;
    @Setter
    private long windowHandle;
    @Setter
    private String[] args;

    private final Engine engine = new Engine();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final WebSocketLoggerImpl webSocketLogger = new WebSocketLoggerImpl();


    @Override
    public void create() {
        ImGui.createContext();
        imGuiGlfw = new ImGuiImplGlfw();
        imGuiGl3 = new ImGuiImplGl3();

        imGuiGlfw.init(windowHandle, true);
        imGuiGl3.init("#version 150");

        var io = ImGui.getIO();
        var fonts = io.getFonts();
        boolean fontLoaded = false;
        var fontPaths = java.util.List.of(
                "C:\\Windows\\Fonts\\segoeui.ttf",
                "C:\\Windows\\Fonts\\arial.ttf"
        );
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

        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        var cameraControl = new CameraControl(camera);
        Gdx.input.setInputProcessor(cameraControl);

        var codeExecSystem = new CodeExecutionSystem(webSocketLogger);
        var atlasManager = new AtlasManagerSystem();
        var shapeRenderer = new ShapeRenderer();
        var batch = new SpriteBatch();
        var inventorySystem = new InventorySystem();
        var structureSystem = new StructureSystem();
        var cloudStorageSystem = new CloudStorageSystem(inventorySystem);
        var worldSystem = new WorldSystem(structureSystem, camera, shapeRenderer);
        var miningSystem = new MiningSystem(cloudStorageSystem, atlasManager, inventorySystem, structureSystem, worldSystem);
        var resourceProcessingSystem = new ResourceProcessingSystem(inventorySystem, cloudStorageSystem, atlasManager, structureSystem, worldSystem);
        var uiRenderingSystem = new UIRenderingSystem(imGuiGlfw, imGuiGl3, camera, cloudStorageSystem, structureSystem, codeExecSystem, miningSystem, resourceProcessingSystem);


        engine.addSystem(structureSystem);
        engine.addSystem(inventorySystem);
        engine.addSystem(worldSystem);
        engine.addSystem(uiRenderingSystem);
        engine.addSystem(miningSystem);
        engine.addSystem(atlasManager);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(resourceProcessingSystem);
        engine.addSystem(new TileRenderingSystem(camera, batch));
        engine.addSystem(new BandwidthSystem());
        engine.addSystem(new KeybindSystem(uiRenderingSystem));


        engine.addSystem(codeExecSystem);
        engine.addSystem(new CodeLoadingSystem(codeExecSystem));
        var game = new GameImpl(engine);
        GameCtx.initialize(game, webSocketLogger);
    }

    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(baos);

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);
        try {
            engine.update(Gdx.graphics.getDeltaTime());
        } catch (Exception e) {
            e.printStackTrace(out);
            webSocketLogger.println(baos.toString());
            baos.reset();
        }
    }

    @Override
    public void dispose() {
        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImGui.destroyContext();
    }
}