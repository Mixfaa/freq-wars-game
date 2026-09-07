package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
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
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;


@Accessors(fluent = true)
public class GameEngineWrapper {
    private final OrthographicCamera camera = new OrthographicCamera();
    private final WebSocketLoggerImpl webSocketLogger = new WebSocketLoggerImpl();
    private final CodeExecutionSystem codeExecutionSystem = new CodeExecutionSystem(webSocketLogger);
    private final CodeLoadingSystem codeLoadingSystem = new CodeLoadingSystem(codeExecutionSystem);

    private final Timer logicTimer = new Timer(1.f / GameConstants.TICKS_PER_SECOND);
    @Getter
    private final Engine engine = new Engine();

    private final List<EntitySystem> renderingSystems = new ArrayList<>();
    private boolean paused = false;
    private boolean initialized = false;

    public GameEngineWrapper() {
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public void createSystems() {
        var networkModel = new NetworkModel();
        var logicContextSystem = new LogicContextSystem();
        var atlasManager = new AtlasManagerSystem();
        engine.addSystem(atlasManager);
        var shapeRenderer = new ShapeRenderer();
        var batch = new SpriteBatch();
        var mapSystem = new MapSystem(shapeRenderer, camera);
        var structureSystem = new StructureSystem(mapSystem);
        var cloudStorageSystem = new CloudStorageSystem(structureSystem, atlasManager, networkModel);
        var structureUpdateSystem = new StructureUpdateSystem(mapSystem, cloudStorageSystem);
        var heatMapService = new HeatMapService(mapSystem);
        var healthSystem = new HealthSystem(mapSystem);

        var serializationSystem = new SerializationSystem(codeExecutionSystem, mapSystem, cloudStorageSystem);
        var minerSystem = new MinerSystem(structureSystem, structureUpdateSystem);
        var resourceProcessingSystem = new ResourceProcessingSystem(structureSystem, structureUpdateSystem, cloudStorageSystem);
        var uiRenderingSystem = new UIRenderingSystem(camera, codeExecutionSystem, structureSystem, mapSystem, serializationSystem, resourceProcessingSystem, structureUpdateSystem, networkModel);

        var enemySystem = new EnemySystem(atlasManager, mapSystem, heatMapService, logicContextSystem);
        var movingSystem = new MovingSystem(mapSystem);
        var damageSystem = new DamageSystem();

        var cameraControl = new CameraControl(camera, uiRenderingSystem);
        Gdx.input.setInputProcessor(cameraControl);

        engine.addSystem(new RadarSystem(networkModel));
        engine.addSystem(networkModel);
        engine.addSystem(mapSystem);
        engine.addSystem(healthSystem);
        engine.addSystem(enemySystem);
        engine.addSystem(movingSystem);
        engine.addSystem(damageSystem);
        engine.addSystem(uiRenderingSystem);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(structureSystem);
        engine.addSystem(minerSystem);
        engine.addSystem(resourceProcessingSystem);
        engine.addSystem(new EntityRenderingSystem(camera, batch));
        engine.addSystem(new RadiusRenderer(camera, shapeRenderer));
        engine.addSystem(new TaskSystem(atlasManager, mapSystem));
        engine.addSystem(logicContextSystem);
        engine.addSystem(uiRenderingSystem);
        engine.addSystem(new QolSystem());
        engine.addSystem(structureUpdateSystem);
        engine.addSystem(serializationSystem);
        engine.addSystem(new WorkloadProviderImpl());

        renderingSystems.addAll(
                List.of(
                        engine.getSystem(MapSystem.class),
                        engine.getSystem(RadiusRenderer.class),
                        engine.getSystem(UIRenderingSystem.class),
                        engine.getSystem(EntityRenderingSystem.class)
                )
        );


        GameImpl gameImpl = new GameImpl(engine);
        GameCtx.initialize(gameImpl, webSocketLogger);
        StructureFactory.initialize(engine);
        codeExecutionSystem.initVariables();

        codeLoadingSystem.reloadProject();
        codeLoadingSystem.startWatching();
    }

    public void update(float deltaTime) {
        codeLoadingSystem.reloadIfRequired();

        if (!initialized) return;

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

    public static void disableEntityListeners(Engine engine) {
        for (EntitySystem system : engine.getSystems())
            if (system instanceof EntityListener listener)
                engine.removeEntityListener(listener);
    }

    public static void restoreEntityListeners(Engine engine) {
        for (EntitySystem system : engine.getSystems())
            if (system instanceof EntityListener listener)
                engine.addEntityListener(listener);
    }

    public void createNewGame() {
        initialized = false;
        disableEntityListeners(engine);
        engine.removeAllEntities();
        for (EntitySystem system : engine.getSystems())
            if (system instanceof InitializableSystem initializableSystem)
                initializableSystem.initialize(Utils.random.nextInt());
        initialized = true;
        restoreEntityListeners(engine);
    }

    public void loadGame(String filename) {
        initialized = false;
        engine.getSystem(SerializationSystem.class).recover(filename);
        initialized = true;
    }

    public boolean paused() {
        return paused;
    }

    public void pause(boolean pause) {
        this.paused = pause;
        for (EntitySystem system : engine.getSystems()) {
            if (renderingSystems.contains(system)) continue;
            system.setProcessing(!paused);
        }
    }
}