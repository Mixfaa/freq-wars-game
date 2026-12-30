package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.core.Logger;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.combat.CombatFeature;
import com.mixfa.freq_wars.internal.logic.industry.EconomyFeature;
import com.mixfa.freq_wars.internal.logic.industry.ProductionFeature;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.health.HealthSystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.radar.RadarSystem;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.NetworkFeature;

import java.util.Random;

/**
 * Installs the playable simulation without graphics, desktop input, scripts or persistence adapters.
 */
public final class Simulation implements AutoCloseable {
    public final Engine engine;
    public final TokenTable tokens = new TokenTable();
    public final GameEvents events = new GameEvents();
    public final WorldSpatialIndex spatial;
    public final EntityFactory entities;
    public final StructureImplOptions options = new StructureImplOptions();
    public final GameImpl game;

    public Simulation(Engine engine, NotificationSink notifications, Logger logger) {
        this.engine = engine;
        entities = new EntityFactory();
        var names = new NameGenerator();
        var mapSystem = new MapSystem();
        var networkFeature = new NetworkFeature(tokens, events, mapSystem);
        var networkModel = networkFeature.model();
        var logicContextSystem = new LogicContextSystem();
        var structureSystem = new StructureSystem(mapSystem, tokens, events);
        var cloudStorageSystem = new CloudStorageSystem(entities, structureSystem, networkModel);
        var structureUpdateSystem = new StructureUpdateSystem(mapSystem, cloudStorageSystem);
        var healthSystem = new HealthSystem(mapSystem);

        var workloadProvider = new WorkloadProviderImpl();
        var enemySystem = new EnemySystem(entities, mapSystem, logicContextSystem, workloadProvider, events);
        spatial = new WorldSpatialIndex(engine);
        var movingSystem = new MovingSystem(mapSystem, spatial);

        installFeatures(new EconomyFeature(cloudStorageSystem, structureSystem));
        engine.addSystem(new RadarSystem(spatial));
        installFeatures(networkFeature);
        engine.addSystem(mapSystem);
        engine.addSystem(healthSystem);
        engine.addSystem(enemySystem);
        engine.addSystem(movingSystem);
        var player = new PlayerSystem(entities, structureSystem, events);
        engine.addSystem(player);
        installFeatures(new CombatFeature(events, player, spatial));
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(structureSystem);
        installFeatures(new ProductionFeature(events, structureSystem, structureUpdateSystem, cloudStorageSystem));
        engine.addSystem(new AscensionSystem(cloudStorageSystem, structureSystem, enemySystem));
        engine.addSystem(logicContextSystem);
        engine.addSystem(new QolSystem());
        engine.addSystem(structureUpdateSystem);
        engine.addSystem(workloadProvider);

        game = new GameImpl(engine, new StructureFactory(engine, entities, names), options, notifications, events);
        GameCtx.initialize(game, logger);
        DefaultImpl.registerDefaults(game);
    }

    private void installFeatures(SimulationFeature... features) {
        for (var feature : features) feature.install(engine);
    }

    public void reset(int seed) {
        var random = new Random(seed);
        engine.removeAllEntities();
        tokens.clear();
        for (EntitySystem system : engine.getSystems())
            if (system instanceof InitializableSystem initializableSystem)
                initializableSystem.initialize(random.nextInt());
    }

    public void tick() {
        engine.update(1f / GameConstants.TICKS_PER_SECOND);
    }

    @Override
    public void close() {
        if (GameCtx.instance() == game) GameCtx.clear();
    }
}
