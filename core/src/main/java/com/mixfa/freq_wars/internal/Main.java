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

public class Main extends ApplicationAdapter {
    private ImGuiImplGlfw imGuiGlfw;
    private ImGuiImplGl3 imGuiGl3;
    @Setter
    private long windowHandle;
    @Setter
    private String[] args;

    private final Engine engine = new Engine();
    private final OrthographicCamera camera = new OrthographicCamera();


    @Override
    public void create() {
        ImGui.createContext();
        imGuiGlfw = new ImGuiImplGlfw();
        imGuiGl3 = new ImGuiImplGl3();

        imGuiGlfw.init(windowHandle, true);
        imGuiGl3.init("#version 150");

        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        var cameraControl = new CameraControl(camera);
        Gdx.input.setInputProcessor(cameraControl);

        var atlasManager = new AtlasManagerSystem();
        var shapeRenderer = new ShapeRenderer();
        var batch = new SpriteBatch();
        var inventorySystem = new InventorySystem();
        var structureSystem = new StructureSystem();
        var cloudStorageSystem = new CloudStorageSystem(inventorySystem);
        var worldSystem = new WorldSystem(camera, shapeRenderer);
        var logger = new WebSocketLoggerImpl();

        engine.addSystem(inventorySystem);
        engine.addSystem(worldSystem);
        engine.addSystem(new ResourceProcessingSystem(inventorySystem, cloudStorageSystem, atlasManager, structureSystem, worldSystem));
        engine.addSystem(atlasManager);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(new MiningSystem(cloudStorageSystem, atlasManager, inventorySystem, structureSystem, worldSystem));
        engine.addSystem(new UIRenderingSystem(imGuiGlfw, imGuiGl3, camera, cloudStorageSystem));
        engine.addSystem(new TileRenderingSystem(camera, batch));
        engine.addSystem(new BandwidthSystem());

        var codeExecSystem = new CodeExecutionSystem(engine, logger);
        engine.addSystem(codeExecSystem);
        engine.addSystem(new CodeLoadingSystem(codeExecSystem));
        var game = new GameImpl(engine);
        GameCtx.initialize(game, logger);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);
        engine.update(Gdx.graphics.getDeltaTime());
    }

    @Override
    public void dispose() {
        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImGui.destroyContext();
    }
}