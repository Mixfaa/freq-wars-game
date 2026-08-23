package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.internal.logic.core.function.EntityDamagePredicate;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.damage.component.JammerControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.RectanglePositionsIterable;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.ArrayList;
import java.util.Map;

public final class StructureFactory {
    private StructureFactory() {
    }

    private static CloudStorageSystem cloudStorageSystem;
    private static StructureSystem structureSystem;
    private static MapSystem mapSystem;
    private static AtlasManagerSystem atlasManagerSystem;
    private static NetworkModel networkModel;

    private static Engine engine;

    private static final EntityFactory structEntityFactory = StaticEntityFactory.modified(
            ent -> {
                ent.flags = Flags.setFlag(ent.flags, Flags.PLAYER_ENTITY | Flags.SERIALIZABLE);
                ent.add(new ControlUnitComponent());
            }
    );


    public static void initialize(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureSystem = eng.getSystem(StructureSystem.class);
        atlasManagerSystem = eng.getSystem(AtlasManagerSystem.class);
        networkModel = eng.getSystem(NetworkModel.class);

        StructureFactory.engine = eng;
    }

    public static void checkBeforeDeployment(int x, int y, StructurePrice price) {
        Utils.checkPos(x, y);
        mapSystem.getWorldMap()[x][y].checkCanPlaceStructure();

        if (price != null)
            cloudStorageSystem.checkResources(price);
    }

    public static <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.RADAR);

        var ent = structEntityFactory.createEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.RADAR));
        ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent,
                Map.of(
                        ResourceType.EXECUTABLE_CODE,
                        10L,
                        ResourceType.METADATA,
                        5L
                ), structureSystem));
        ent.add(NameComponent.fakeRadarName());
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);

        var radarCmp = ent.addAndReturn(new RadarComponent(ent));
        var impl = creator.create(inventory, radarCmp.controlUnit);
        ent.add(structureSystem.createComponent(ent, inventory, StructureType.RADAR, impl));

        engine.addEntity(ent);


        cloudStorageSystem.tryPayFor(StructurePrice.RADAR);

        return impl;
    }

    public static <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.JAMMER);

        var ent = structEntityFactory.createEntity();
        ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent, Map.of(ResourceType.METADATA, 5L), structureSystem));
        ent.add(NameComponent.fakeJammerName());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.JAMMER));
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(new DamageComponent(
                500,
                10 * GameConstants.TILE_HEIGHT,
                DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                EntityDamagePredicate.JammerDamagePredicate.instance
        ));
        ent.add(new JammerComponent());

        var jammerController = new JammerControlUnitImpl(ent);
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);
        var impl = creator.create(inventory, jammerController);
        var inventoryCmp = structureSystem.createComponent(
                ent,
                inventory,
                StructureType.JAMMER,
                impl
        );
        ent.add(inventoryCmp);

        engine.addEntity(ent);

        cloudStorageSystem.tryPayFor(StructurePrice.JAMMER);

        return impl;
    }

    public static <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.HEALER);
        var ent = structEntityFactory.createEntity();

        ent.add(
                ResourceConsumerComponent.withDefault2SecTimer(ent,
                        Map.of(ResourceType.EXECUTABLE_CODE, 5L),
                        structureSystem)
        );
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(new HealingComponent(10, GameConstants.TILE_HEIGHT * 10));
        ent.add(NameComponent.fakeHealerName());
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);
        var impl = creator.create(inventory);
        ent.add(structureSystem.createComponent(ent, inventory, StructureType.HEALER, impl));
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.HEALER));

        engine.addEntity(ent);

        cloudStorageSystem.tryPayFor(StructurePrice.HEALER);

        return impl;
    }


    public static <T extends Structure> T deployBigMiner(int x, int y, int side, StructureCreators.SimpleStructure<T> creator) {
        var coordinates = new RectanglePositionsIterable(x, y, side, side);

        for (Vector2i coord : coordinates) {
            Utils.checkPos(coord.x(), coord.y());
            var worldStatus = mapSystem.getStatus(coord.x(), coord.y());
            if (!worldStatus.mapTile().canPlaceStructure())
                throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");
        }

        cloudStorageSystem.checkResources(StructurePrice.MINER);

        var entity = structEntityFactory.createEntity();
        var tiles = new ArrayList<WorldMapTile>();
        for (Vector2i coord : coordinates) {
            var tile = mapSystem.getWorldMap()[coord.x()][coord.y()];
            tiles.add(tile);
        }

        entity.add(PositionComponent.tile(x, y, side, side, PositionType.STATIC));
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.MINER));
        entity.add(HealthComponent.forMiner());
        entity.add(NameComponent.fakeExtractorName());
        entity.add(new MinerComponent(tiles));
        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var impl = creator.create(inventory);
        entity.add(structureSystem.createComponent(entity, inventory, StructureType.MINER, impl));

        engine.addEntity(entity);

        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        return impl;
    }

    public static <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.MINER);
        var worldStatus = mapSystem.getStatus(x, y);

        var tile = worldStatus.mapTile();
        if (!(tile instanceof WorldMapTile.OreDeposit oreDeposit))
            throw new GameException("Cannot deploy miner on tile without ore");

        var entity = structEntityFactory.createEntity();
        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
        entity.add(HealthComponent.forMiner());
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.MINER));
        entity.add(NameComponent.fakeExtractorName());
        entity.add(new MinerComponent(oreDeposit));
        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var impl = creator.create(inventory);
        entity.add(structureSystem.createComponent(entity, inventory, StructureType.MINER, impl));

        engine.addEntity(entity);
        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        return impl;
    }

    public static <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.PROCESSOR);

        var entity = structEntityFactory.createEntity();
        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
        entity.add(HealthComponent.forProcessor());
        var nameCmp = entity.addAndReturn(NameComponent.fakeProcessorName());

        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var resourceProcessorComp = entity.addAndReturn(new ResourceProcessorComponent(entity));

        var impl = creator.create(inventory, resourceProcessorComp.resourceProcessingUnit);
        var structCmp = entity.addAndReturn(structureSystem.createComponent(entity, inventory, StructureType.PROCESSOR, impl));
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.PROCESSOR));


        structCmp.structControl.data().add(new NetworkStructData.WorkloadData("Workload of: " + nameCmp.name, Flags.extractId(entity.flags)));

        engine.addEntity(entity);
        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR);
        return impl;
    }

    public static <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.TRANSMITTER);

        var ent = structEntityFactory.createEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TRANSMITTER));
        ent.add(NameComponent.fakeTransmitterName());

        var inv = new StructureControlImpl(ent, networkModel, structureSystem);
        var impl = creator.create(inv);
        ent.add(structureSystem.createComponent(ent, inv, StructureType.TRANSMITTER, impl));
        ent.add(new TransmitterComponent());

        engine.addEntity(ent);

        cloudStorageSystem.tryPayFor(StructurePrice.TRANSMITTER);

        return impl;
    }

    public static <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.STRUCTURE);

        var ent = structEntityFactory.createEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.DATABASE));
        ent.add(HealthComponent.forStructure());
        ent.add(NameComponent.fakeStructureName());
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);

        var impl = creator.create(inventory);
        ent.add(structureSystem.createComponent(ent, inventory, StructureType.OTHER, impl));

        engine.addEntity(ent);
        cloudStorageSystem.tryPayFor(StructurePrice.STRUCTURE);
        return impl;
    }


}