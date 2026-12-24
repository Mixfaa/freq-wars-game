package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.core.Logger;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.animation.AnimationSystem;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;

import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.health.HealthSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.mining.MiningSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.radar.RadarSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.weapon.WeaponSystem;
import com.mixfa.freq_wars.internal.logic.wire.NetworkRouterImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.Random;

/** Installs the playable simulation without graphics, desktop input, scripts or persistence adapters. */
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
        var networkModel = new NetworkModel(tokens, events);
        var logicContextSystem = new LogicContextSystem();
        var mapSystem = new MapSystem();
        var structureSystem = new StructureSystem(mapSystem, tokens, events);
        var cloudStorageSystem = new CloudStorageSystem(entities, structureSystem, networkModel);
        var structureUpdateSystem = new StructureUpdateSystem(mapSystem, cloudStorageSystem);
        var healthSystem = new HealthSystem(mapSystem);

        var minerSystem = new MiningSystem(structureSystem, structureUpdateSystem);
        var resourceProcessingSystem = new ResourceProcessingSystem(structureSystem, structureUpdateSystem, cloudStorageSystem);
        var enemySystem = new EnemySystem(entities, mapSystem, logicContextSystem);
        spatial = new WorldSpatialIndex(engine);
        var movingSystem = new MovingSystem(mapSystem, spatial);
        var damageSystem = new DamageSystem(spatial);

        engine.addSystem(new PowerSystem());
        engine.addSystem(new ResearchSystem(cloudStorageSystem, structureSystem));
        engine.addSystem(new RadarSystem(networkModel, spatial));
        engine.addSystem(networkModel);
        engine.addSystem(new NetworkRouterImpl(networkModel, options::routingPredicate));
        engine.addSystem(mapSystem);
        engine.addSystem(healthSystem);
        engine.addSystem(enemySystem);
        engine.addSystem(movingSystem);
        var player = new PlayerSystem(entities, structureSystem, events);
        engine.addSystem(player);
        engine.addSystem(new WeaponSystem(events, player, spatial));
        engine.addSystem(new AnimationSystem(events));
        engine.addSystem(damageSystem);
        engine.addSystem(cloudStorageSystem);
        engine.addSystem(structureSystem);
        engine.addSystem(new ProductionStats(events));

        engine.addSystem(minerSystem);
        engine.addSystem(resourceProcessingSystem);
        engine.addSystem(new AscensionSystem(cloudStorageSystem, structureSystem, enemySystem));
        engine.addSystem(logicContextSystem);
        engine.addSystem(new QolSystem());
        engine.addSystem(structureUpdateSystem);
        engine.addSystem(new WorkloadProviderImpl());

        game = new GameImpl(engine, new StructureFactory(engine, entities, names), options, notifications);
        GameCtx.initialize(game, logger);
        DefaultImpl.registerDefaults(game);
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

    @Override public void close() {
        if (GameCtx.instance() == game) GameCtx.clear();
    }
}
