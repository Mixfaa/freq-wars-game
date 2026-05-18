package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.model.InventoryImpl;
import com.mixfa.freq_wars.internal.utils.Pools;
import com.mixfa.freq_wars.internal.utils.Security;

import java.util.Collections;
import java.util.Map;

public class InventorySystem extends EntitySystem {
    private MiningSystem miningSystem;

    @Override
    public void addedToEngine(Engine engine) {
        miningSystem = engine.getSystem(MiningSystem.class);
    }

    public Map<ResourceType, Long> resourcesOf(Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        return Collections.unmodifiableMap(inventory.resources);
    }

    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        inventory.resources.compute(type, (k, v) -> v == null ? amount : v + amount);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var availiableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availiableAmount < amount) throw new IllegalStateException("Not enough resources");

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
            throw new IllegalStateException("Not enough resources");

        resources.put(type, currentAmount - amount);
        return Pools.oreTokenHandlePool()
                .obtain().setup(amount, type, inventoryId);
    }

    public void put(ResourceToken t, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = inventory.inventoryId;

        if (t.inventoryId() != inventoryId)
            throw new IllegalStateException("Token does not belong to this inventory");

        Security.useOreToken(t, token -> {
            var type = token.resourceType();
            var amount = token.amount();

            var currentAmount = resources.getOrDefault(type, 0L);
            resources.put(type, currentAmount + amount);
        });
    }

    public Inventory makeInventoryFor(Structure structure) {
        switch (structure) {
            case Miner miner -> {
                var entity = miningSystem.findEntityForMiner(miner);
                if (entity == null) throw new IllegalStateException("Miner entity not found");
                return new InventoryImpl(entity, this);
            }
            default -> throw new IllegalStateException("Unexpected value: " + structure);
        }
    }
}
