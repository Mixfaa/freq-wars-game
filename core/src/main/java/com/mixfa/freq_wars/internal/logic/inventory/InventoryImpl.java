package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.ResourceTokenReceivedListener;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InventoryImpl implements Inventory {
    public final Entity entity;
    private final InventorySystem inventorySystem;
    public final Set<ResourceTokenReceivedListener> onTokenReceived = new HashSet<>();

    public InventoryImpl(Entity entity, InventorySystem inventorySystem) {
        this.entity = entity;
        this.inventorySystem = inventorySystem;
    }

    @Override
    public long id() {
        return StructureComponent.mapper.get(entity).inventoryId;
    }

    @Override
    public NetworkStructure getStructure() {
        return StructureComponent.mapper.get(entity).networkNode;
    }

    @Override
    public Map<ResourceType, Long> resources() {
        return inventorySystem.resourcesOf(entity);
    }

    @Override
    public ResourceToken obtain(ResourceType type, long amount) {
        return inventorySystem.obtain(type, amount, entity);
    }

    @Override
    public void release(ResourceToken t) {
        inventorySystem.release(t, entity);
    }

    @Override
    public void send(ResourceToken token, NetworkStructure networkStructure, long flags) {
        inventorySystem.sendToken(
                entity,
                Utils.castResourceToken(token),
                Utils.castNetworkNode(networkStructure),
                flags
        );
    }

    @Override
    public void subscribeReceive(ResourceTokenReceivedListener listener) {
        onTokenReceived.add(listener);
    }

    @Override
    public void unsubscribeReceive(ResourceTokenReceivedListener listener) {
        onTokenReceived.remove(listener);
    }
}
