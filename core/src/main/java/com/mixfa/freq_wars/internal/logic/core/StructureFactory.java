package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.damage.component.JammerControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.RectanglePositionsIterable;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Function;

public final class StructureFactory {
    private final CloudStorageSystem cloudStorageSystem;
    private final StructureSystem structureSystem;
    private final MapSystem mapSystem;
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

    private enum ElectricalEquipment implements Structure {INSTANCE}

    public void deployPower(int x, int y, StructureType type) {
        var definition = StructureDefinition.of(type);
        if (!definition.powerEquipment()) throw new GameException("Expected power equipment");
        deploy(x, y, 1, definition, NameComponent.named(type.name().replace('_', ' ')),
            _ -> {
            }, _ -> ElectricalEquipment.INSTANCE);
    }

    public void deployOutpost(int x, int y) {
        String error = StructureDefinition.OUTPOST.placementError(mapSystem, x, y);
        if (error != null) throw new GameException(error);
        var district = District.at(x, y);
        deploy(x, y, 1, StructureDefinition.OUTPOST, NameComponent.named(district.title),
            entity -> entity.add(new OutpostComponent(district)), DefaultImpl::outpost);
    }

    public <T extends Structure> T deployRadar(int x, int y, StructureCreators.Radar<T> creator) {
        return deploy(x, y, 1, StructureDefinition.RADAR, names.fakeRadarName(), _ -> {
            },
            ctrl -> creator.create(ctrl, ctrl.entity.getComponent(RadarComponent.class).controlUnit));
    }

    public <T extends Structure> T deployJammer(int x, int y, StructureCreators.Jammer<T> creator) {
        return deploy(x, y, 1, StructureDefinition.JAMMER, names.fakeJammerName(), _ -> {
            },
            ctrl -> creator.create(ctrl, new JammerControlUnitImpl(ctrl.entity)));
    }

    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deploy(x, y, 1, StructureDefinition.REPAIR, names.fakeHealerName(), _ -> {
        }, creator::create);
    }

    public <T extends Structure> T deployBigMiner(int x, int y, int side, StructureCreators.SimpleStructure<T> creator) {
        if (side != 2 && side != 3) throw new GameException("Miner side must be 2 or 3");
        var tiles = new ArrayList<WorldMapTile>();
        for (var coord : new RectanglePositionsIterable(x, y, side, side)) {
            if (!mapSystem.canDeployOnTile(coord.x(), coord.y()))
                throw new GameException("Cannot deploy miner on non-empty tile or tile without ore");
            tiles.add(mapSystem.getWorldMap()[coord.x()][coord.y()]);
        }
        return deploy(x, y, side, StructureDefinition.BIG, StructureDefinition.bigMinerPrice(side),
            names.fakeExtractorName(), entity -> entity.add(new MinerComponent(tiles)), creator::create);
    }

    public <T extends Structure> T deployMiner(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        String error = StructureDefinition.DRILL.placementError(mapSystem, x, y);
        if (error != null) throw new GameException(error);
        var deposit = (WorldMapTile.OreDeposit) mapSystem.getStatus(x, y).mapTile();
        return deploy(x, y, 1, StructureDefinition.DRILL, names.fakeExtractorName(),
            entity -> entity.add(new MinerComponent(deposit)), creator::create);
    }

    public <T extends Structure> T deployProcessor(int x, int y, StructureCreators.Processor<T> creator) {
        return deploy(x, y, 1, StructureDefinition.CPU, names.fakeProcessorName(), _ -> {
            },
            ctrl -> creator.create(ctrl, ResourceProcessorComponent.mapper.get(ctrl.entity).resourceProcessingUnit));
    }

    public <T extends Structure> T deployTransmitter(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deploy(x, y, 1, StructureDefinition.RELAY, names.fakeTransmitterName(), _ -> {
        }, creator::create);
    }

    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deploy(x, y, 1, StructureDefinition.ROUTER, names.fakeStructureName(), _ -> {
        }, creator::create);
    }

    public <T extends Structure> T deployPortableJammer(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        return deploy(x, y, 1, StructureDefinition.PORTABLE, names.fakeJammerName(), _ -> {
        }, creator::create);
    }

    private <T extends Structure> T deploy(int x, int y, int side, StructureDefinition definition,
                                           NameComponent name, Consumer<Entity> placement,
                                           Function<StructureControlImpl, T> creator) {
        return deploy(x, y, side, definition, definition.price, name, placement, creator);
    }

    private <T extends Structure> T deploy(int x, int y, int side, StructureDefinition definition,
                                           StructurePrice price, NameComponent name, Consumer<Entity> placement,
                                           Function<StructureControlImpl, T> creator) {
        if (definition.research != null) engine.getSystem(ResearchSystem.class).require(definition.research);
        checkBeforeDeployment(x, y, price);
        var entity = createStructure();
        entity.add(PositionComponent.tile(x, y, side, side, PositionType.STATIC));
        entity.add(side == 1 ? HealthComponent.forStructure() : HealthComponent.forMiner());
        entity.add(name);
        placement.accept(entity);
        definition.assembleNew(entity, structureSystem);

        var inventory = new StructureControlImpl(entity, networkModel, structureSystem);
        var impl = creator.apply(inventory);
        entity.add(structureSystem.createComponent(entity, inventory, definition.structure, impl));
        int id = Flags.extractId(entity.flags);
        definition.attachControlData(inventory, id);

        engine.addEntity(entity);
        cloudStorageSystem.tryPayFor(price);
        structureSystem.events.publish(new GameEvent.StructureBuilt(entity, id, definition.structure, x, y));
        return impl;
    }
}
