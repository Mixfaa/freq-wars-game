package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.utils.Pools;
import com.mixfa.freq_wars.internal.utils.Security;

import java.util.Collections;
import java.util.Map;

public class InventorySystem extends EntitySystem {
    public Map<ResourceType, Long> resourcesOf(Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        return Collections.unmodifiableMap(inventory.resources);
    }

    public void invokeOnResourceAdded(
            InventoryComponent inventoryComponent,
            ResourceType type, long amount
    ) {
        inventoryComponent.inventory.onResourcesAccepted().forEach(consumer -> consumer.accept(type, amount));
    }

    public void invokeOnResourceAdded(
            InventoryComponent inventoryComponent,
            Map<ResourceType, Long> resources
    ) {
        resources.forEach((type, amount) -> invokeOnResourceAdded(inventoryComponent, type, amount));
    }

    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        inventory.resources.compute(type, (k, v) -> v == null ? amount : v + amount);

        invokeOnResourceAdded(inventory, type, amount);
    }

    public void putUnsafe(Map<ResourceType, Long> resources, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        resources.forEach((type, amount) ->
                inventory.resources.compute(type, (k, v) -> v == null ? amount : v + amount)
        );

        invokeOnResourceAdded(inventory, resources);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var availiableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availiableAmount < amount) throw new GameException("Not enough resources");

        inventory.resources.put(type, availiableAmount - amount);
    }

    public boolean tryTakeUnsafe(Map<ResourceType, Long> costs, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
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

    public ResourceToken take(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = inventory.inventoryId;

        var currentAmount = resources.getOrDefault(type, 0L);
        if (currentAmount < amount)
            throw new GameException("Not enough resources");

        resources.put(type, currentAmount - amount);
        return Pools.oreTokenHandlePool()
                .obtain().setup(amount, type, inventoryId);
    }

    public void put(ResourceToken t, Entity entity) {
        if (t == null) return;
        var inventory = InventoryComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = inventory.inventoryId;

        if (t.inventoryId() != inventoryId)
            throw new GameException("Token does not belong to this inventory");

        Security.useOreToken(t, token -> {
            var type = token.resourceType();
            var amount = token.amount();

            var currentAmount = resources.getOrDefault(type, 0L);
            resources.put(type, currentAmount + amount);
        });

        invokeOnResourceAdded(inventory, t.resourceType(), t.amount());
    }

    public InventoryComponent createComponent(Entity entity) {
        return new InventoryComponent(entity, this);
    }
}
