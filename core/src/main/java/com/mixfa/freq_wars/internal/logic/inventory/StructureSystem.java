package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.api.model.StructurePrice;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdaterData;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkPacketListener;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Collections;
import java.util.Map;

public class StructureSystem extends EntitySystem implements EntityListener {
    private final NetworkModel networkModel;
    private final MapSystem mapSystem;
    private static final Family family = Family.all(StructureComponent.class).get();
    private final NetworkPacketListener networkPacketListener = (source, receiver, packet, flags) -> {
        if (packet instanceof ResourceToken token)
            TokenTable.getInstance().setInventoryId(token.id(), StructureComponent.mapper.get(receiver.entity()).inventoryId);
        this.sendUnsafe(receiver.entity(), packet, source, flags);
    };

    public StructureSystem(NetworkModel networkModel, MapSystem mapSystem, StructureUpdateSystem structureUpdate) {

        this.networkModel = networkModel;
        this.mapSystem = mapSystem;

        structureUpdate.registerUpdater(
                new StructureUpdaterData(
                        StructureComponent.mapper::has,
                        this::upgradeStructure,
                        StructurePrice.STRUCTURE_UPDATE
                )
        );
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(family, this);
    }

    public NetworkNodeImpl addToNetwork(Entity entity) {
        return networkModel.addNode(entity, networkPacketListener);
    }

    public void upgradeStructure(Entity ent) {
        var structCmp = StructureComponent.mapper.get(ent);
        structCmp.level = structCmp.level.nextLevel();
    }

    public StructureComponent createComponent(Entity ent, StructureControlImpl inventory,
                                              StructureType type) {
        assert inventory.entity == ent;
        return new StructureComponent(type, ent, inventory, this);
    }

    public Map<ResourceType, Long> resourcesOf(Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        return Collections.unmodifiableMap(inventory.resources);
    }

    private void onResourceReceived(StructureComponent inventoryComponent, NetworkPacket packet, NetworkStructure source, long flags) {

        var allSkipped = true;
        for (var entry : inventoryComponent.structControl.onTokenReceived.entrySet()) {
            var isEnabled = entry.getValue();
            if (!isEnabled) continue;

            var listener = entry.getKey();
            var result = listener.onPacketReceived(inventoryComponent.structControl, packet, source, flags);
            if (result == PacketReceivedResult.PROCESSED) {
                allSkipped = false;
                break;
            }
        }

        if (allSkipped) {
            if (packet instanceof ResourceToken token)
                inventoryComponent.structControl.putToken(token);
        }
    }

    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var inventoryCmp = StructureComponent.mapper.get(entity);
        if (inventoryCmp == null)
            throw new GameException("Inventory not found for entity: " + entity);

        var token = TokenTable.getInstance().createToken(type, inventoryCmp.inventoryId, amount);
        sendUnsafe(entity, token, null, 0);
    }

    public void sendUnsafe(Entity target, NetworkPacket packet, NetworkStructure source, long flags) {
        var inventory = StructureComponent.mapper.get(target);
        onResourceReceived(inventory, packet, source, flags);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
        if (!tryTake(type, amount, entity))
            throw new GameException("Not enough resources");
    }

    public boolean tryTake(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availableAmount < amount)
            return false;

        inventory.resources.put(type, availableAmount - amount);
        return true;
    }


    public boolean hasEnoughResources(StructurePrice price, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : price.getCosts().entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        return true;
    }

    public boolean tryTakeMulti(Map<ResourceType, Long> costs, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            availableResources.compute(oreType, (_, value) -> value == null ? 0 : value - cost);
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

    public void sendPacket(Entity entity, NetworkPacket packet, NetworkNodeImpl receiverImpl, long flags) {
        var inventory = StructureComponent.mapper.get(entity);
        var inventoryImpl = inventory.structControl;

        if (!inventoryImpl.getStructure().ports().contains(receiverImpl))
            return;

        HealthComponent.checkWorking(entity);

        Utils.checkPacket(packet, inventory);

        inventory.networkNode.send(receiverImpl, packet, flags);
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        networkModel.removeNode(structCmp.networkNode);
    }

    private static boolean isTransmitter(Entity entity) {
        return Flags.hasFlag(entity.flags, Flags.PLAYER_ENTIY) && TransmitterComponent.mapper.has(entity) && StructureComponent.mapper.has(entity);
    }

    public boolean trySendToTransmitter(Entity entity, NetworkPacket packet, long flags) {
        var structCmp = StructureComponent.mapper.get(entity);
        var posCmp = PositionComponent.mapper.get(entity);

        var transmitters = mapSystem.findStructuresAround(
                posCmp.tilePosX(), posCmp.tilePosX(),
                TransmitterComponent.RADIUS_TILES, true,
                StructureSystem::isTransmitter);

        if (transmitters.isEmpty()) return false;
        var transmitter = transmitters.iterator().next();

        var transmitterStructCmp = StructureComponent.mapper.get(transmitter);

        HealthComponent.checkWorking(entity);
        Utils.checkPacket(packet, structCmp);

        structCmp.networkNode.send(transmitterStructCmp.networkNode, packet, flags);
        return true;
    }
}