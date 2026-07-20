package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkPacketListener;

import java.util.Collections;
import java.util.Map;

public class StructureSystem extends EntitySystem implements EntityListener {
    private final NetworkModel networkModel;
    private static final Family family = Family.all(StructureComponent.class).get();
    private final NetworkPacketListener networkPacketListener = (source, receiver, packet, flags) -> {
        if (packet instanceof ResourceToken token)
            TokenTable.getInstance().setInventoryId(token.id(), StructureComponent.mapper.get(receiver.entity()).inventoryId);
        this.sendUnsafe(receiver.entity(), packet, source, flags);
    };

    public StructureSystem(NetworkModel networkModel) {

        this.networkModel = networkModel;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(family, this);
    }

    public NetworkNodeImpl addToNetwork(Entity entity) {
        return networkModel.addNode(entity, networkPacketListener);
    }

    public StructureComponent createComponent(Entity ent, Structure structure, StructureControlImpl inventory,
                                              StructureType type) {
        assert inventory.entity == ent;
        return new StructureComponent(structure, type, ent, inventory, this);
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
        var availiableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availiableAmount < amount)
            return false;

        inventory.resources.put(type, availiableAmount - amount);
        return true;
    }

    public boolean tryTakeMulti(Map<ResourceType, Long> costs, Entity entity) {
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

    public void sendPacket(Entity entity, NetworkPacket packet, NetworkNodeImpl receiverImpl, long flags) {
        var inventory = StructureComponent.mapper.get(entity);
        var inventoryImpl = inventory.structControl;

        if (!inventoryImpl.getStructure().ports().contains(receiverImpl))
            return;
        var healthCmp = HealthComponent.mapper.get(entity);
        if (healthCmp != null && !healthCmp.isWorking())
            throw new GameException("Structure can`t send tokens, it is broken");


        if (packet instanceof ResourceTokenImpl token) {
            token.checkConsumed();

            if (token.inventoryId() != inventory.inventoryId)
                throw new GameException("Token does not belong to this inventory");
        }

        StructureComponent.mapper.get(entity).networkNode.send(receiverImpl, packet, flags);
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