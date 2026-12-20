package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeLoadingSystem;
import com.mixfa.freq_wars.internal.logic.control.CameraControl;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.QolSystem;
import com.mixfa.freq_wars.internal.logic.core.StructureFactory;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.core.shared.CopypasteBuffer;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.health.HealthSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.mining.MinerSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.radar.RadarSystem;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.rendering.GameRenderer;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.task.TaskSystem;
import com.mixfa.freq_wars.internal.logic.ui.ErrorDisplay;
import com.mixfa.freq_wars.internal.logic.ui.NetworkDataEditMenuRenderer;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.Random;

@Accessors(fluent = true)
public class GameEngineWrapper {
    private final Random random = new Random();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final WebSocketLoggerImpl webSocketLogger = new WebSocketLoggerImpl();
    private final CodeExecutionSystem codeExecutionSystem = new CodeExecutionSystem(webSocketLogger);
    private final CodeLoadingSystem codeLoadingSystem = new CodeLoadingSystem(codeExecutionSystem);

    @Getter
    private final Engine engine = new Engine();

    @Getter private final NotificationDisplay notifications = new NotificationDisplay();
    @Getter private final ErrorDisplay errors = new ErrorDisplay();
    private final TokenTable tokens = new TokenTable();
    private GameRenderer renderer;
    private GameLoop loop;
    private boolean paused = false;

    public GameEngineWrapper() {
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public void createSystems() {
        var entities = new EntityFactory();
        var names = new NameGenerator();
        var networkModel = new NetworkModel(tokens);
        var logicContextSystem = new LogicContextSystem();
        var atlasManager = new AtlasManagerSystem();
        engine.addSystem(atlasManager);
        var mapSystem = new MapSystem();
        var structureSystem = new StructureSystem(mapSystem, tokens, notifications);
        var cloudStorageSystem = new CloudStorageSystem(entities, structureSystem, atlasManager, networkModel);
        var structureUpdateSystem = new StructureUpdateSystem(mapSystem, cloudStorageSystem);
        var healthSystem = new HealthSystem(mapSystem);

        var serializationSystem = new SerializationSystem(entities, tokens, notifications, codeExecutionSystem, mapSystem, cloudStorageSystem);
        var minerSystem = new MinerSystem(structureSystem, structureUpdateSystem);
        var resourceProcessingSystem = new ResourceProcessingSystem(structureSystem, structureUpdateSystem, cloudStorageSystem);
        var enemySystem = new EnemySystem(entities, atlasManager, mapSystem, logicContextSystem);
        var movingSystem = new MovingSystem(mapSystem);
        var damageSystem = new DamageSystem();

        engine.addSystem(new RadarSystem(networkModel));
        engine.addSystem(networkModel);
        engine.addSystem(mapSystem);
        engine.addSystem(healthSystem);
        engine.addSystem(enemySystem);
        engine.addSystem(movingSystem);
        engine.addSystem(damageSystem);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(structureSystem);
        engine.addSystem(minerSystem);
        engine.addSystem(resourceProcessingSystem);
        engine.addSystem(new TaskSystem(entities, names, atlasManager, mapSystem));
        engine.addSystem(logicContextSystem);
        engine.addSystem(new QolSystem());
        engine.addSystem(structureUpdateSystem);
        engine.addSystem(serializationSystem);
        engine.addSystem(new WorkloadProviderImpl());

        var options = new StructureImplOptions();
        var game = new GameImpl(engine, new StructureFactory(engine, entities, names), options, notifications);
        GameCtx.initialize(game, webSocketLogger);
        DefaultImpl.registerDefaults(game);

        var clipboard = new CopypasteBuffer(notifications);
        var ui = new UIRenderingSystem(new SystemsContainer(
                game, options, clipboard, new NetworkDataEditMenuRenderer(clipboard),
                codeExecutionSystem, structureSystem, mapSystem, networkModel, serializationSystem,
                resourceProcessingSystem, structureUpdateSystem, camera, errors, notifications));
        Gdx.input.setInputProcessor(new CameraControl(camera, ui));
        renderer = new GameRenderer(engine, camera, mapSystem, ui);
        loop = new GameLoop(engine, renderer::render, webSocketLogger::logException);

        codeExecutionSystem.initVariables();

        codeLoadingSystem.reloadProject();
        codeLoadingSystem.startWatching();
    }

    public void update(float deltaTime) {
        codeLoadingSystem.reloadIfRequired();

        try {
            loop.frame(deltaTime, paused);
        } catch (Exception e) {
            webSocketLogger.logException(e);
        }
    }

    public boolean isControlProcessingPaused() {
        return renderer.isControlProcessingPaused();
    }

    public void resetClock() {
        loop.reset();
    }

    public void createNewGame() {
        resetClock();
        engine.removeAllEntities();
        tokens.clear();
        for (EntitySystem system : engine.getSystems())
            if (system instanceof InitializableSystem initializableSystem)
                initializableSystem.initialize(random.nextInt());
    }

    public boolean paused() {
        return paused;
    }

    public void pause(boolean pause) {
        this.paused = pause;
    }

    public void dispose() {
        codeLoadingSystem.dispose();
        codeExecutionSystem.dispose();
        GameCtx.clear();
        renderer.dispose();
        engine.getSystem(AtlasManagerSystem.class).getAtlas().dispose();
    }

    public void exit() {
        System.exit(0);
    }
}
