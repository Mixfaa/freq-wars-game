package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.internal.logic.damage.DamageSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.damage.component.JammerControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Map;

public final class StructureFactory {
    private StructureFactory() {
    }

    private static CloudStorageSystem cloudStorageSystem;
    private static ResourceProcessingSystem resourceProcessingSystem;
    private static StructureSystem structureSystem;
    private static MapSystem mapSystem;
    private static DamageSystem damageSystem;
    private static AtlasManagerSystem atlasManagerSystem;
    private static NetworkModel networkModel;

    private static Engine engine;

    public static void initialize(Engine eng) {
        cloudStorageSystem = eng.getSystem(CloudStorageSystem.class);
        resourceProcessingSystem = eng.getSystem(ResourceProcessingSystem.class);
        mapSystem = eng.getSystem(MapSystem.class);
        structureSystem = eng.getSystem(StructureSystem.class);
        damageSystem = eng.getSystem(DamageSystem.class);
        atlasManagerSystem = eng.getSystem(AtlasManagerSystem.class);
        networkModel = eng.getSystem(NetworkModel.class);

        StructureFactory.engine = eng;
    }

    public static void checkBeforeDeployment(int x, int y, StructurePrice price) {
        Utils.checkPos(x, y);
        mapSystem.getWorldMap()[x][y].checkCanPlaceStructure();

        if (price != null)
            cloudStorageSystem.tryPayFor(price);
    }

    public static <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.JAMMER);
        var dmgCmp = new DamageComponent(
                500,
                10 * 32,
                DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                FrequencyFunction.SinFreqFunction.getInstance()
        );

        var ent = EntityFactory.createPlayerStructure();
        ent.add(ResourceConsumerComponent.withDefaultTimer(ent, Map.of(ResourceType.METADATA, 10L), structureSystem));
        ent.add(NameComponent.fakeJammerName());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.JAMMER));
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(dmgCmp);
        ent.add(new RadiusComponent(() -> dmgCmp.maxRadius));

        var jammerController = new JammerControlUnitImpl(ent, dmgCmp, damageSystem);
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);
        var inventoryCmp = structureSystem.createComponent(
                ent,
                inventory,
                StructureType.DEFENCE
        );
        ent.add(inventoryCmp);
        var impl = creator.create(inventory, jammerController);

        engine.addEntity(ent);

        return impl;
    }

    public static <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        checkBeforeDeployment(x, y, StructurePrice.HEALER);
        var ent = EntityFactory.createPlayerStructure();

        ent.add(
                ResourceConsumerComponent.withDefaultTimer(ent,
                        Map.of(ResourceType.EXECUTABLE_CODE, 10L),
                        structureSystem)
        );
        var healingCmp = new HealingComponent(10, 32 * 10);
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(healingCmp);
        ent.add(new RadiusComponent(() -> healingCmp.radius));
        ent.add(NameComponent.fakeHealerName());
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);
        ent.add(structureSystem.createComponent(ent, inventory, StructureType.DEFENCE));
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.HEALER));

        var impl = creator.create(inventory);

        engine.addEntity(ent);

        return impl;
    }

    public static <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        cloudStorageSystem.tryPayFor(StructurePrice.MINER);

        var worldStatus = mapSystem.getStatus(x, y);
        if (!worldStatus.entityClean() || worldStatus.mapClean())
            throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");

        var tile = worldStatus.mapTile();
        if (!(tile instanceof WorldMapTile.OreDeposit oreDeposit))
            throw new GameException("Cannot deploy miner on tile without ore");

        var entity = EntityFactory.createPlayerStructure();
        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
        entity.add(HealthComponent.forMiner());
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.MINER));
        entity.add(NameComponent.fakeExtractorName());
        entity.add(new MinerComponent(oreDeposit));
        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        entity.add(structureSystem.createComponent(entity, inventory, StructureType.MINER));
        var impl = creator.create(inventory);

        engine.addEntity(entity);

        return impl;
    }

    public static <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> creator) {
        cloudStorageSystem.tryPayFor(StructurePrice.PROCESSOR);

        if (!mapSystem.getStatus(x, y).fullyClean())
            throw new GameException("Cannot deploy resource processor on non-cleaned cell");

        var entity = EntityFactory.createPlayerStructure();
        entity.add(PositionComponent.tile(x, y, PositionType.STATIC));
        entity.add(HealthComponent.forProcessor());
        var nameCmp = entity.addAndReturn(NameComponent.fakeProcessorName());

        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var resourceProcessorComp = entity.addAndReturn(new ResourceProcessorComponent(entity, resourceProcessingSystem));

        var structCmp = entity.addAndReturn(structureSystem.createComponent(entity, inventory, StructureType.PROCESSOR));
        entity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.PROCESSOR));

        var impl = creator.create(inventory, resourceProcessorComp.resourceProcessingUnit);

        structCmp.structControl.data().add(new NetworkStructData.WorkloadData("Workload of: " + nameCmp.name, resourceProcessorComp.resourceProcessingUnit));

        engine.addEntity(entity);

        return impl;
    }

    public static <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        mapSystem.checkTileForDeployment(x, y);

        var ent = EntityFactory.createPlayerStructure();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TRANSMITTER));
        ent.add(NameComponent.fakeTransmitterName());
        ent.add(RadiusComponent.inTiles(TransmitterComponent.RADIUS_TILES));

        var inv = new StructureControlImpl(ent, networkModel, structureSystem);
        ent.add(structureSystem.createComponent(ent, inv, StructureType.TRANSMITTER));
        ent.add(new TransmitterComponent());

        var impl = creator.create(inv);
        engine.addEntity(ent);

        return impl;
    }

    public static <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        var posStatus = mapSystem.getStatus(x, y);
        if (!posStatus.entityClean() || posStatus.mapTile().isObstacle())
            throw new GameException("Can't deploy structure on non empty position");

        cloudStorageSystem.tryPayFor(StructurePrice.STRUCTURE);

        var ent = EntityFactory.createPlayerStructure();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.STRUCTURE));
        ent.add(HealthComponent.forStructure());
        ent.add(NameComponent.fakeStructureName());
        var inventory = new StructureControlImpl(ent, networkModel, structureSystem);

        ent.add(structureSystem.createComponent(ent, inventory, StructureType.OTHER));

        var impl = creator.create(inventory);

        engine.addEntity(ent);
        return impl;
    }
}