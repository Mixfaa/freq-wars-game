package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.Timer;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeLoadingSystem;
import com.mixfa.freq_wars.internal.logic.control.CameraControl;
import com.mixfa.freq_wars.internal.logic.core.HeatMapService;
import com.mixfa.freq_wars.internal.logic.core.LogicUpdateSupport;
import com.mixfa.freq_wars.internal.logic.core.QolSystem;
import com.mixfa.freq_wars.internal.logic.core.StructureFactory;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.group.GroupSystem;
import com.mixfa.freq_wars.internal.logic.health.HealthSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.mining.MinerSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.radar.RadarSystem;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.rendering.EntityRenderingSystem;
import com.mixfa.freq_wars.internal.logic.rendering.RadiusRenderer;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.task.TaskSystem;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import imgui.ImGui;
import imgui.extension.imnodes.ImNodes;
import imgui.extension.implot.ImPlot;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Main extends ApplicationAdapter {
    private ImGuiImplGlfw imGuiGlfw;
    private ImGuiImplGl3 imGuiGl3;
    @Setter
    private long windowHandle;
    @Setter
    private String[] args;

    @Getter
    private final Engine engine = new Engine();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final WebSocketLoggerImpl webSocketLogger = new WebSocketLoggerImpl();

    @Getter
    private static Main instance;

    private static GameImpl gameImpl;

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

        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        var networkModel = new NetworkModel();
        var groupSystem = new GroupSystem();
        var logicContextSystem = new LogicContextSystem();
        var codeExecSystem = new CodeExecutionSystem(webSocketLogger);
        var atlasManager = new AtlasManagerSystem();
        engine.addSystem(atlasManager);
        var shapeRenderer = new ShapeRenderer();
        var batch = new SpriteBatch();
        var mapSystem = new MapSystem(shapeRenderer, camera);
        var structureUpdateSystem = new StructureUpdateSystem(mapSystem);
        var inventorySystem = new StructureSystem(mapSystem, structureUpdateSystem);
        var cloudStorageSystem = new CloudStorageSystem(inventorySystem, atlasManager, networkModel);
        var heatMapService = new HeatMapService(mapSystem);
        var healthSystem = new HealthSystem(mapSystem);

        var serializationSystem = new SerializationSystem(codeExecSystem, mapSystem);
        var minerSystem = new MinerSystem(inventorySystem, structureUpdateSystem);
        var resourceProcessingSystem = new ResourceProcessingSystem(inventorySystem, structureUpdateSystem, cloudStorageSystem);
        var uiRenderingSystem = new UIRenderingSystem(imGuiGlfw, imGuiGl3, camera, codeExecSystem, inventorySystem, mapSystem, groupSystem, serializationSystem, resourceProcessingSystem, structureUpdateSystem, networkModel);

        var enemySystem = new EnemySystem(atlasManager, mapSystem, heatMapService, logicContextSystem);
        var movingSystem = new MovingSystem(mapSystem);
        var damageSystem = new DamageSystem();
        var codeLoadingSystem = new CodeLoadingSystem(codeExecSystem);

        var cameraControl = new CameraControl(camera, uiRenderingSystem);
        Gdx.input.setInputProcessor(cameraControl);

        engine.addSystem(new RadarSystem(networkModel));
        engine.addSystem(networkModel);
        engine.addSystem(groupSystem);
        engine.addSystem(mapSystem);
        engine.addSystem(healthSystem);
        engine.addSystem(enemySystem);
        engine.addSystem(movingSystem);
        engine.addSystem(damageSystem);
        engine.addSystem(uiRenderingSystem);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(inventorySystem);
        engine.addSystem(minerSystem);
        engine.addSystem(resourceProcessingSystem);
        engine.addSystem(new EntityRenderingSystem(camera, batch));
        engine.addSystem(new RadiusRenderer(camera, shapeRenderer));
        engine.addSystem(new TaskSystem(atlasManager, mapSystem));
        engine.addSystem(codeExecSystem);
        engine.addSystem(codeLoadingSystem);
        engine.addSystem(logicContextSystem);
        engine.addSystem(uiRenderingSystem);
        engine.addSystem(new QolSystem());
        engine.addSystem(structureUpdateSystem);
        engine.addSystem(serializationSystem);
        engine.addSystem(new WorkloadProviderImpl());

        var renderingSystems = new ArrayList<>(List.of(
                engine.getSystem(EntityRenderingSystem.class),
                engine.getSystem(RadiusRenderer.class),
                engine.getSystem(UIRenderingSystem.class),
                engine.getSystem(EntityRenderingSystem.class)
        ));

        gameImpl = new GameImpl(engine, (paused) -> {
            for (EntitySystem system : engine.getSystems()) {
                if (renderingSystems.contains(system)) continue;

                system.setProcessing(paused);
            }
            for (EntitySystem renderingSystem : renderingSystems)
                renderingSystem.setProcessing(paused);
        });
        GameCtx.initialize(gameImpl, webSocketLogger);
        StructureFactory.initialize(engine);
        codeExecSystem.initVariables();

        codeLoadingSystem.reloadProject();
        codeLoadingSystem.startWatching();
    }

    private final Timer logicTimer = new Timer(1.f / GameConstants.TICKS_PER_SECOND);

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f);

        var deltaTime = Gdx.graphics.getDeltaTime();
        LogicUpdateSupport.logicDeltaTime += deltaTime;
        if (logicTimer.update(deltaTime) > 0)
            LogicUpdateSupport.updateLogic = true;

        try {
            engine.update(deltaTime);
        } catch (Exception e) {
            e.printStackTrace();
            webSocketLogger.logException(e);
        }
        if (LogicUpdateSupport.updateLogic) {
            LogicUpdateSupport.updateLogic = false;
            LogicUpdateSupport.logicDeltaTime = 0f;
        }
    }

    @Override
    public void dispose() {
        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImNodes.destroyContext();
        ImPlot.destroyContext();
        ImGui.destroyContext();
    }
}