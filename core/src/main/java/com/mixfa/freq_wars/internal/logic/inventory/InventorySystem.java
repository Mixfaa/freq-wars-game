package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.TokenReceiveListener;

import java.util.Collections;
import java.util.Map;

public class InventorySystem extends EntitySystem implements EntityListener {
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;
    private CloudStorageSystem cloudStorageSystem;
    private final NetworkModel networkModel;
    private static final Family family = Family.all(StructureComponent.class).get();
    private final TokenReceiveListener tokenReceiveListener = (source, receiver, token, flags) -> {
        TokenTable.getInstance().setInventoryId(token.id(), StructureComponent.mapper.get(receiver.entity()).inventoryId);
        this.sendUnsafe(receiver.entity(), token, source, flags);
    };

    public InventorySystem(AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem, NetworkModel networkModel) {
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
        this.networkModel = networkModel;
    }

    @Override
    public void addedToEngine(Engine engine) {
        cloudStorageSystem = engine.getSystem(CloudStorageSystem.class);
        engine.addEntityListener(family, this);
    }

    public NetworkNodeImpl addToNetwork(Entity entity) {
        return networkModel.addNode(entity, tokenReceiveListener);
    }

    public StructureComponent createComponent(Entity ent, Structure structure, InventoryImpl inventory,
                                              StructureType type) {
        assert inventory.entity == ent;
        return new StructureComponent(structure, type, ent, inventory, this);
    }

    public Map<ResourceType, Long> resourcesOf(Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        return Collections.unmodifiableMap(inventory.resources);
    }

    private void onResourceReceived(StructureComponent inventoryComponent, ResourceToken token, NetworkStructure source,
                                    long flags) {
        for (var listener : inventoryComponent.inventory.onTokenReceived)
            listener.onResourceReceived(inventoryComponent.inventory, token, source, flags);
    }

    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var inventoryCmp = StructureComponent.mapper.get(entity);
        if (inventoryCmp == null)
            throw new GameException("Inventory not found for entity: " + entity);

        var token = TokenTable.getInstance().createToken(type, inventoryCmp.inventoryId, amount);
        sendUnsafe(entity, token, null, 0);
    }

    public void sendUnsafe(Entity target, ResourceToken token, NetworkStructure source, long flags) {
        var inventory = StructureComponent.mapper.get(target);
        onResourceReceived(inventory, token, source, flags);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
        if (!tryTake(type, amount, entity))
            throw new GameException("Not enough resources");
    }

    public boolean tryTake(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availiableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availiableAmount < amount)
            return false;

        inventory.resources.put(type, availiableAmount - amount);
        return true;
    }

    public boolean tryTakeUnsafe(Map<ResourceType, Long> costs, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availiableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availiableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            availiableResources.compute(oreType, (_, value) -> value == null ? 0 : value - cost);
        }

        return true;
    }

    public ResourceToken obtain(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = inventory.inventoryId;

        var currentAmount = resources.getOrDefault(type, 0L);
        if (currentAmount < amount)
            throw new GameException("Not enough resources");

        resources.put(type, currentAmount - amount);
        return TokenTable.getInstance().createToken(type, inventoryId, amount);
    }

    public void release(ResourceToken token, Entity entity) {
        if (token == null)
            return;
        var inventory = StructureComponent.mapper.get(entity);
        var inventoryId = inventory.inventoryId;

        if (token.inventoryId() != inventoryId)
            throw new GameException("Token does not belong to this inventory");

        token.consume();

        inventory.resources.merge(token.resourceType(), token.amount(), Long::sum);
    }

    public void sendToken(Entity entity, ResourceTokenImpl tokenImpl, NetworkNodeImpl receiverImpl, long flags) {
        var inventory = StructureComponent.mapper.get(entity);
        var inventoryImpl = inventory.inventory;

        if (!inventoryImpl.getStructure().connections().contains(receiverImpl))
            return;

        tokenImpl.checkConsumed();

        if (tokenImpl.inventoryId() != inventory.inventoryId)
            throw new GameException("Token does not belong to this inventory");

        StructureComponent.mapper.get(entity).networkNode.send(receiverImpl, tokenImpl, flags);
    }

    public <T extends Structure> T deployTransmitter(int x, int y,
                                                     StructureCreators.SimpleStructure<T> structureCreator) {
        mapSystem.checkTileForDeployment(x, y);

        var ent = EntityFactory.createPlayerEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(HealthComponent.forStructure());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TRANSMITTER));
        ent.add(NameComponent.fakeTransmitterName());
        ent.add(RadiusComponent.inTiles(TransmitterComponent.RADIUS_TILES));

        var inv = new InventoryImpl(ent, this);
        var impl = structureCreator.create(inv);
        ent.add(createComponent(ent, impl, inv, StructureType.TRANSMITTER));
        ent.add(new TransmitterComponent());

        getEngine().addEntity(ent);

        return impl;
    }

    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        var posStatus = mapSystem.getStatus(x, y);
        if (!posStatus.entityClean() || posStatus.mapTile().isObstacle())
            throw new GameException("Can't deploy structure on non empty position");

        cloudStorageSystem.tryPayFor(StructurePrice.STRUCTURE);

        var ent = EntityFactory.createPlayerEntity();
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.STRUCTURE));
        ent.add(HealthComponent.forStructure());
        ent.add(NameComponent.fakeStructureName());
        var inventory = new InventoryImpl(ent, this);
        var impl = creator.create(inventory);
        var invComp = createComponent(ent, impl, inventory, StructureType.OTHER);
        ent.add(invComp);

        getEngine().addEntity(ent);
        return impl;
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        networkModel.removeNode(structCmp.networkNode);
    }
}