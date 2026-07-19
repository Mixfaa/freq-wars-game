package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.Inventory;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.event.EventSubscriber;
import com.mixfa.freq_wars.internal.logic.event.EventSystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Collections;
import java.util.Map;

public class CloudStorageSystem extends LogicEntitySystem implements EventSubscriber.OnResourceMoved {
    private final Entity cloudStorageEntity;
    private final InventorySystem inventorySystem;

    private final int cloudStoreInventoryId;

    private static final class CloudStorageStructureImpl implements Structure {
        public CloudStorageStructureImpl(Inventory inventory) {
            inventory.subscribeReceive((inv, token, source, flags) -> {
                inv.release(token);
            });
        }
    }

    public CloudStorageSystem(InventorySystem inventorySystem, EventSystem eventSystem, AtlasManagerSystem atlasManagerSystem) {
        this.inventorySystem = inventorySystem;
        this.cloudStorageEntity = EntityFactory.createPlayerEntity(Flags.CLOUD_STORAGE);
        cloudStorageEntity.add(PositionComponent.tile(64, 64, PositionType.STATIC));
        cloudStorageEntity.add(NameComponent.named("Evil"));
        var inventory = new InventoryImpl(cloudStorageEntity, inventorySystem);
        var inventoryComp = inventorySystem.createComponent(cloudStorageEntity, new CloudStorageStructureImpl(inventory), inventory, StructureType.CLOUD_STORAGE);
        cloudStorageEntity.add(inventoryComp);
        cloudStorageEntity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.EVIL_CORE));

        this.cloudStoreInventoryId = inventoryComp.inventoryId;
        for (ResourceType value : ResourceType.values())
            inventorySystem.putUnsafe(value, 500, cloudStorageEntity);

        eventSystem.subscribe(this);
    }

    public Map<ResourceType, Long> getStorage() {
        return Collections.unmodifiableMap(StructureComponent.mapper.get(cloudStorageEntity).resources);
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntity(cloudStorageEntity);
    }

    public void putToStorage(ResourceToken ot) {
        inventorySystem.release(ot, cloudStorageEntity);
    }

    public void tryPayFor(StructurePrice price) {
        if (!inventorySystem.tryTakeUnsafe(price.getCosts(), cloudStorageEntity))
            throw new GameException("Not enough resources to pay for: " + price.name());
    }

    @Override
    public void onResourceMoved(int inventoryFromId, int inventoryToId, ResourceToken token) {
        if (inventoryToId != cloudStoreInventoryId)
            return;

        putToStorage(token);
    }
}