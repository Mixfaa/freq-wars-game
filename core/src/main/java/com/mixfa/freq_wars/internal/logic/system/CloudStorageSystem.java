package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.component.InventoryComponent;

import java.util.Collections;
import java.util.Map;

public class CloudStorageSystem extends EntitySystem {
    private final Entity cloudStorageEntity = new Entity() {{
        add(new InventoryComponent());
    }};

    private final InventorySystem inventorySystem;

    public CloudStorageSystem(InventorySystem inventorySystem) {
        this.inventorySystem = inventorySystem;
    }

    public Map<ResourceType, Long> getStorage() {
        return Collections.unmodifiableMap(InventoryComponent.mapper.get(cloudStorageEntity).resources);
    }

    public int inventoryId() {
        return InventoryComponent.mapper.get(cloudStorageEntity).inventoryId;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntity(cloudStorageEntity);
    }

    public void putToStorage(ResourceToken ot) {
        inventorySystem.put(ot, cloudStorageEntity);
    }

    public boolean tryPayFor(Map<ResourceType, Long> costs) {
       return inventorySystem.tryTakeUnsafe(costs, cloudStorageEntity);
    }
}
