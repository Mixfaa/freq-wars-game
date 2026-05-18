package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.Inventory;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.system.InventorySystem;

import java.util.Map;

public class InventoryImpl implements Inventory {
    private final Entity entity;
    private final InventorySystem inventorySystem;

    public InventoryImpl(Entity entity, InventorySystem inventorySystem) {
        if (InventoryComponent.mapper.get(entity) == null)
            throw new IllegalStateException("Entity does not have an inventory");

        this.entity = entity;
        this.inventorySystem = inventorySystem;
    }

    @Override
    public Map<ResourceType, Long> resources() {
        return inventorySystem.resourcesOf(entity);
    }

    @Override
    public ResourceToken take(ResourceType type, long amount) {
        return inventorySystem.take(type, amount, entity);
    }

    @Override
    public void put(ResourceToken t) {
        inventorySystem.put(t, entity);
    }
}
