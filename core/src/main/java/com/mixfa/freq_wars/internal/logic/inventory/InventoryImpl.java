package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.control.Inventory;

import org.apache.commons.lang3.function.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;


public class InventoryImpl implements Inventory {
    public final Entity entity;
    private final InventorySystem inventorySystem;
    public final List<TriConsumer<Inventory, ResourceType, Long>> onResourcesAdded = new ArrayList<>();
    public final Map<ResourceType, InstantTransferData> instantTransfers = new HashMap<>();

    public InventoryImpl(Entity entity, InventorySystem inventorySystem) {
        this.entity = entity;
        this.inventorySystem = inventorySystem;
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
    public void sendToNearestTransmitter(ResourceType type, long amount, long flags) {
        inventorySystem.sendToNearestTransmitter(this, type, amount, flags);
    }

    @Override
    public void subscribeOnResourceAdded(TriConsumer<Inventory, ResourceType, Long> consumer) {
        onResourcesAdded.add(consumer);
    }

    @Override
    public void unsubscribeOnResourceAdded(TriConsumer<Inventory, ResourceType, Long>  consumer) {
        onResourcesAdded.remove(consumer);
    }

    @Override
    public void setInstantTransfer(ResourceType type, Structure structure) {
        inventorySystem.addInstantTransfer(type, entity, structure);
    }

    @Override
    public void clearInstantTransfer(ResourceType type) {
        instantTransfers.remove(type);
    }

    @Override
    public void clearInstantTransfers() {
        instantTransfers.clear();
    }
}
