package com.mixfa.freq_wars.internal.logic.inventory;

import java.util.Collections;
import java.util.Map;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.event.EventSubscriber;
import com.mixfa.freq_wars.internal.logic.event.EventSystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.inventory.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.OpticFiberSystem;

public class CloudStorageSystem extends LogicEntitySystem implements EventSubscriber.OnResourceMoved {
    private final Entity cloudStorageEntity;
    private final InventorySystem inventorySystem;

    private final int cloudStoreInventoryId;

    public CloudStorageSystem(InventorySystem inventorySystem, EventSystem eventSystem,
            AtlasManagerSystem atlasManagerSystem, OpticFiberSystem opticFiberSystem) {
        this.inventorySystem = inventorySystem;
        this.cloudStorageEntity = EntityFactory.createPlayerEntity(Flags.CLOUD_STORAGE);
        var inventoryComp = inventorySystem.createComponent(cloudStorageEntity);
        cloudStorageEntity.add(inventoryComp);
        cloudStorageEntity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.EVIL_CORE));
        cloudStorageEntity.add(PositionComponent.tile(64, 64, PositionType.STATIC));
        cloudStorageEntity.add(NameComponent.named("Evil"));
        cloudStorageEntity.add(new StructureComponent(null, StructureType.CLOUD_STORAGE));

        this.cloudStoreInventoryId = inventoryComp.inventoryId;
        for (ResourceType value : ResourceType.values())
            inventorySystem.putUnsafe(value, 500, cloudStorageEntity);

        eventSystem.subscribe(this);
        opticFiberSystem.getNetworkModel().addTerminatingNode(cloudStorageEntity, this::onResource);
    }

    public void onResource(Entity source, ResourceType type, long amount) {
        InventoryComponent.mapper.get(cloudStorageEntity).resources.merge(type, amount, Long::sum);
    }

    public Map<ResourceType, Long> getStorage() {
        return Collections.unmodifiableMap(InventoryComponent.mapper.get(cloudStorageEntity).resources);
    }

    public int inventoryId() {
        return cloudStoreInventoryId;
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
