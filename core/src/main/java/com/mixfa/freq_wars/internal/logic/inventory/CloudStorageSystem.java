package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StaticEntityFactory;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import org.apache.commons.lang3.function.FailableRunnable;

import java.util.Collections;
import java.util.Map;

public class CloudStorageSystem extends LogicEntitySystem {
    private final Entity cloudStorageEntity;
    private final StructureSystem structureSystem;

    private static final class CloudStorageStructureImpl implements Structure, PacketReceivedHandler {
        public CloudStorageStructureImpl(StructureControl structureControl) {
            structureControl.subscribeReceive(this);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token)
                structureControl.putToken(token);

            return PacketReceivedResult.PROCESSED;
        }
    }

    public CloudStorageSystem(StructureSystem structureSystem, AtlasManagerSystem atlasManagerSystem, NetworkModel networkModel) {
        this.structureSystem = structureSystem;
        this.cloudStorageEntity = StaticEntityFactory.instance().createPlayerEntity(Flags.CLOUD_STORAGE | Flags.SERIALIZABLE);
        cloudStorageEntity.add(PositionComponent.tile(64, 64, PositionType.STATIC));
        cloudStorageEntity.add(NameComponent.named("Evil"));
        var inventory = new StructureControlImpl(cloudStorageEntity, networkModel, structureSystem);
        var inventoryComp = structureSystem.createComponent(cloudStorageEntity, inventory, StructureType.CLOUD_STORAGE, new CloudStorageStructureImpl(inventory));
        cloudStorageEntity.add(inventoryComp);

        cloudStorageEntity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.EVIL_CORE));

        for (ResourceType value : ResourceType.values())
            structureSystem.putUnsafe(value, 500, cloudStorageEntity);
    }

    public Map<ResourceType, Long> getStorage() {
        return Collections.unmodifiableMap(StructureComponent.mapper.get(cloudStorageEntity).resources);
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntity(cloudStorageEntity);
    }

    public void putToStorage(ResourceToken ot) {
        structureSystem.release(ot, cloudStorageEntity);
    }

    public void tryPayFor(StructurePrice price) {
        if (!structureSystem.tryTakeMulti(price.getCosts(), cloudStorageEntity))
            throw new GameException("Not enough resources to pay for: " + price.name());
    }

    public boolean hasEnoughResources(StructurePrice price) {
        return structureSystem.hasEnoughResources(price, cloudStorageEntity);
    }
    public void checkResources(StructurePrice price) {
        if (!hasEnoughResources(price))
            throw new GameException("Not enough resources to pay for: " + price.name());
    }
}