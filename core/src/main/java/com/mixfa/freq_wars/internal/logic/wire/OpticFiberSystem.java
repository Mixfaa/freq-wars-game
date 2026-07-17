package com.mixfa.freq_wars.internal.logic.wire;

import java.util.function.Supplier;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.RouterComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNode;

import lombok.Getter;

public class OpticFiberSystem extends LogicEntitySystem implements EntityListener {
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;

    @Getter
    private final NetworkModel networkModel = NetworkModel.create();

    public OpticFiberSystem(AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem) {
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(PositionComponent.class, StructureComponent.class).get(), this);
    }

    public Router deployRouter(int x, int y, Supplier<Router> implSupplier) {
        mapSystem.checkTileForDeployment(x, y);

        var ent = EntityFactory.createPlayerEntity(Flags.ROUTING_PART);
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.ROUTER));
        ent.add(NameComponent.fakeRouterName());
        var impl = implSupplier.get();
        ent.add(new StructureComponent(impl, StructureType.ROUTER));
        ent.add(new RouterComponent(impl, networkModel.addRoutingNode(ent, impl)));

        getEngine().addEntity(ent);
        return impl;
    }

    public Router deployTransmitter(int x, int y, Supplier<Router> implSupplier) {
        mapSystem.checkTileForDeployment(x, y);

        var ent = EntityFactory.createPlayerEntity(Flags.ROUTING_PART);
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TRANSMITTER));
        ent.add(NameComponent.fakeTransmitterName());
        ent.add(RadiusComponent.inTiles(TransmitterComponent.RADIUS_TILES));

        var impl = implSupplier.get();
        ent.add(new StructureComponent(impl, StructureType.TRANSMITTER));
        var networkNode = networkModel.addSourceNode(ent, impl);
        ent.add(new TransmitterComponent(impl, networkNode));

        getEngine().addEntity(ent);

        return impl;
    }

    public void sendToNearestTransmitter(Entity source, ResourceType type, long amount, long flags) {
        var positionCmp = PositionComponent.mapper.get(source);

        var transmitters = mapSystem.findStructuresAround(positionCmp.tilePosX(), positionCmp.tilePosY(),
                TransmitterComponent.RADIUS_TILES, true, TransmitterComponent.mapper::has);
        var table = networkModel.getTable();
        for (Entity transmitter : transmitters) {
            TransmitterComponent.mapper.get(transmitter).sourceNode.emitSignal(table, type, amount, flags);
            return;
        }
        throw new GameException("Transmitter not found");
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        if (structCmp.type != StructureType.ROUTER && structCmp.type != StructureType.TRANSMITTER)
            return;
        NetworkNode nodeToRemove = switch (structCmp.type) {
        case ROUTER -> RouterComponent.mapper.get(entity).routingNode;
        case TRANSMITTER -> TransmitterComponent.mapper.get(entity).sourceNode;
        default -> null;
        };

        if (nodeToRemove != null)
            networkModel.removeNode(nodeToRemove);

    }
}
