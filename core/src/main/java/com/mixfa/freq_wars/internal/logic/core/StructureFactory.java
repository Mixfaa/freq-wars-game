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
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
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
    private final CloudStorageSystem cloudStorageSystem;
    private final StructureSystem structureSystem;
    private final MapSystem mapSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final NetworkModel networkModel;
    private final Engine engine;
    private final EntityFactory entities;
    private final NameGenerator names;

    public StructureFactory(Engine eng, EntityFactory entities, NameGenerator names) {
        this.entities = entities;
        this.names = names;
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureSystem = eng.getSystem(StructureSystem.class);
        atlasManagerSystem = eng.getSystem(AtlasManagerSystem.class);
        networkModel = eng.getSystem(NetworkModel.class);

        engine = eng;
    }

    private Entity createStructure() {
        return entities.createPlayerEntity(Flags.SERIALIZABLE).add(new ControlUnitComponent());
    }

    public void checkBeforeDeployment(int x, int y, StructurePrice price) {
        Utils.checkPos(x, y);
        mapSystem.getWorldMap()[x][y].checkCanPlaceStructure();

        if (price != null)
            cloudStorageSystem.checkResources(price);
    }

    public <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.RADAR,
                StructureType.RADAR,
                StructurePrice.RADAR,
                names.fakeRadarName(),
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

    public <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.JAMMER,
                StructureType.JAMMER,
                StructurePrice.JAMMER,
                names.fakeJammerName(),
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

    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.HEALER,
                StructureType.HEALER,
                StructurePrice.HEALER,
                names.fakeHealerName(),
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

    public <T extends Structure> T deployBigMiner(int x, int y, int side, StructureCreators.SimpleStructure<T> creator) {
        if (side != 2 && side != 3) throw new GameException("Miner side must be 2 or 3");
        var coordinates = new RectanglePositionsIterable(x, y, side, side);

        for (Vector2i coord : coordinates) {
            if (!mapSystem.canDeployOnTile(coord.x(), coord.y()))
                throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");
        }

        cloudStorageSystem.checkResources(StructurePrice.MINER);

        var entity = createStructure();
        var tiles = new ArrayList<WorldMapTile>();
        for (Vector2i coord : coordinates)
            tiles.add(mapSystem.getWorldMap()[coord.x()][coord.y()]);

        entity.add(PositionComponent.tile(x, y, side, side, PositionType.STATIC));
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.MINER));
        entity.add(HealthComponent.forMiner());
        entity.add(names.fakeExtractorName());
        entity.add(new MinerComponent(tiles));
        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var impl = creator.create(inventory);
        entity.add(structureSystem.createComponent(entity, inventory, StructureType.MINER, impl));

        engine.addEntity(entity);

        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        return impl;
    }

    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        var worldStatus = mapSystem.getStatus(x, y);

        var tile = worldStatus.mapTile();
        if (!(tile instanceof WorldMapTile.OreDeposit oreDeposit))
            throw new GameException("Cannot deploy miner on tile without ore");

        return deployAny(x, y,
                AtlasManagerSystem.Texture.MINER,
                StructureType.MINER,
                StructurePrice.MINER,
                names.fakeExtractorName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new MinerComponent(oreDeposit)),
                creator::create,
                _ -> {
                });
    }

    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.PROCESSOR,
                StructureType.PROCESSOR,
                StructurePrice.PROCESSOR,
                names.fakeProcessorName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new ResourceProcessorComponent(ent)),
                ctrl -> {
                    var resourceProcessorCmp = ctrl.entity.getComponent(ResourceProcessorComponent.class);
                    return creator.create(ctrl, resourceProcessorCmp.resourceProcessingUnit);
                },
                ent -> ent.getComponent(StructureComponent.class)
                        .structControl.data().add(new NetworkStructData.WorkloadData("Workload", Flags.extractId(ent.flags))));
    }

    public <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.TRANSMITTER,
                StructureType.TRANSMITTER,
                StructurePrice.TRANSMITTER,
                names.fakeTransmitterName(),
                HealthComponent.forStructure(),
                ent -> ent.add(new TransmitterComponent()),
                creator::create,
                _ -> {
                }
        );
    }

    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.STRUCTURE,
                StructureType.DATABASE,
                StructurePrice.STRUCTURE,
                names.fakeStructureName(),
                HealthComponent.forStructure(),
                _ -> {
                },
                creator::create,
                _ -> {
                });
    }

    public <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deployAny(x, y,
                AtlasManagerSystem.Texture.PORTABLE_JAMMER,
                StructureType.PORTABLE_JAMMER,
                StructurePrice.PORTABLE_JAMMER,
                names.fakeJammerName(),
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

    private <T extends Structure> T deployAny(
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
        var ent = createStructure();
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