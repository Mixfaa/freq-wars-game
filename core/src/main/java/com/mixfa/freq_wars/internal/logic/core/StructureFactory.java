package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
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
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.RectanglePositionsIterable;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.ArrayList;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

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
        return deployAny(x, y,
                AtlasManagerSystem.Texture.RADAR,
                StructureType.RADAR,
                StructurePrice.RADAR,
                NameComponent.fakeRadarName(),
                HealthComponent.forStructure(),
                ent -> {
                    ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent,
                            Map.of(
                                    ResourceType.EXECUTABLE_CODE,
                                    10L,
                                    ResourceType.METADATA,
                                    5L
                            ), structureSystem));
                    ent.add(new RadarComponent(ent));
                },
                ctrl -> {
                    var radarCmp = ctrl.entity.getComponent(RadarComponent.class);
                    return creator.create(ctrl, radarCmp.controlUnit);
                },
                _ -> {
                });
    }

    public static <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.JAMMER,
                StructureType.JAMMER,
                StructurePrice.JAMMER,
                NameComponent.fakeJammerName(),
                HealthComponent.forStructure(),
                ent -> {
                    ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent,
                            Map.of(
                                    ResourceType.METADATA,
                                    5L
                            ), structureSystem));
                    ent.add(new DamageComponent(
                            500,
                            10 * GameConstants.TILE_HEIGHT,
                            DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                            EntityDamagePredicate.JammerDamagePredicate.instance
                    ));
                    ent.add(new JammerComponent());
                },
                ctrl -> {
                    var jammerController = new JammerControlUnitImpl(ctrl.entity);
                    return creator.create(ctrl, jammerController);
                },
                _ -> {
                });
    }

    public static <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.HEALER,
                StructureType.HEALER,
                StructurePrice.HEALER,
                NameComponent.fakeHealerName(),
                HealthComponent.forStructure(),
                ent -> {
                    ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent,
                            Map.of(ResourceType.EXECUTABLE_CODE, 5L),
                            structureSystem));
                    ent.add(new HealingComponent(10, GameConstants.TILE_HEIGHT * 10));
                },
                creator::create,
                _ -> {
                });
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
        for (Vector2i coord : coordinates)
            tiles.add(mapSystem.getWorldMap()[coord.x()][coord.y()]);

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
        var worldStatus = mapSystem.getStatus(x, y);

        var tile = worldStatus.mapTile();
        if (!(tile instanceof WorldMapTile.OreDeposit oreDeposit))
            throw new GameException("Cannot deploy miner on tile without ore");

        return deployAny(x, y,
                AtlasManagerSystem.Texture.MINER,
                StructureType.MINER,
                StructurePrice.MINER,
                NameComponent.fakeExtractorName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new MinerComponent(oreDeposit)),
                creator::create,
                _ -> {
                });
    }

    public static <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.PROCESSOR,
                StructureType.PROCESSOR,
                StructurePrice.PROCESSOR,
                NameComponent.fakeProcessorName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new ResourceProcessorComponent(ent)),
                ctrl -> {
                    var resourceProcessorCmp = ctrl.entity.getComponent(ResourceProcessorComponent.class);
                    return creator.create(ctrl, resourceProcessorCmp.resourceProcessingUnit);
                },
                ent -> ent.getComponent(StructureComponent.class)
                        .structControl.data().add(new NetworkStructData.WorkloadData("Workload", Flags.extractId(ent.flags))));
//
//        checkBeforeDeployment(x, y, StructurePrice.PROCESSOR);
//
//        var entity = structEntityFactory.createEntity();
//        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
//        entity.add(HealthComponent.forProcessor());
//        var nameCmp = entity.addAndReturn(NameComponent.fakeProcessorName());
//
//        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
//        var resourceProcessorComp = entity.addAndReturn(new ResourceProcessorComponent(entity));
//
//        var impl = creator.create(inventory, resourceProcessorComp.resourceProcessingUnit);
//        var structCmp = entity.addAndReturn(structureSystem.createComponent(entity, inventory, StructureType.PROCESSOR, impl));
//        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.PROCESSOR));
//
//
//        structCmp.structControl.data().add(new NetworkStructData.WorkloadData("Workload of: " + nameCmp.name, Flags.extractId(entity.flags)));
//
//        engine.addEntity(entity);
//        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR);
//        return impl;
    }

    public static <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.TRANSMITTER,
                StructureType.TRANSMITTER,
                StructurePrice.TRANSMITTER,
                NameComponent.fakeTransmitterName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new TransmitterComponent()),
                creator::create,
                _ -> {
                }
        );
    }

    public static <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.STRUCTURE,
                StructureType.DATABASE,
                StructurePrice.STRUCTURE,
                NameComponent.fakeStructureName(),
                HealthComponent.forStructure(),
                _ -> {
                },
                creator::create,
                _ -> {
                });
    }

    public static <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.PORTABLE_JAMMER,
                StructureType.PORTABLE_JAMMER,
                StructurePrice.PORTABLE_JAMMER,
                NameComponent.fakeJammerName(),
                HealthComponent.forStructure(),
                ent -> {
                    ent.add(ResourceConsumerComponent.withDefault2SecTimer(ent, Map.of(ResourceType.METADATA, 2L), structureSystem));
                    ent.add(new DamageComponent(
                            500,
                            4 * GameConstants.TILE_HEIGHT,
                            DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                            EntityDamagePredicate.SimpleRadiusDamagePredicate.instance
                    ));
                },
                creator::create,
                _ -> {
                });
    }

    private static <T extends Structure> T deployAny(
            int x, int y, AtlasManagerSystem.Texture texture,
            StructureType type,
            StructurePrice price,
            NameComponent nameCmp,
            HealthComponent healthCmp,
            Consumer<Entity> preImplCreate,
            Function<StructureControlImpl, T> implSupplier,
            Consumer<Entity> postImplCreate
    ) {
        checkBeforeDeployment(x, y, price);
        var ent = structEntityFactory.createEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(atlasManagerSystem.getComponentFor(texture));
        ent.add(healthCmp);
        ent.add(nameCmp);

        preImplCreate.accept(ent);

        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);
        var impl = implSupplier.apply(inventory);
        ent.add(structureSystem.createComponent(ent, inventory, type, impl));

        postImplCreate.accept(ent);

        engine.addEntity(ent);
        cloudStorageSystem.tryPayFor(price);

        return impl;
    }
}