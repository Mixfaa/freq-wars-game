package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class CloudStorageSystem extends LogicEntitySystem implements InitializableSystem {
    private final EntityFactory entities;
    private final StructureSystem structureSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final NetworkModel networkModel;

    private static final class CloudStorageStructureImpl implements Structure, PacketHandler {
        public CloudStorageStructureImpl(StructureControl control) {
            control.addPacketHandler(this);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token)
                structureControl.putToken(token);

            return PacketReceivedResult.PROCESSED;
        }
    }

    private static class CloudStorageComponent implements Component {
        public static final Family family = Family.all(CloudStorageComponent.class).get();
    }

    public Entity getCloudStorageEntity() {
        return getEngine().getEntitiesFor(CloudStorageComponent.family).first();
    }

    public void putToStorage(ResourceToken ot) {
        structureSystem.release(ot, getCloudStorageEntity());
    }

    public void tryPayFor(StructurePrice price) {
        if (!structureSystem.tryTakeMulti(price.getCosts(), getCloudStorageEntity()))
            throw new GameException("Not enough resources to pay for: " + price.name());
    }

    public boolean hasEnoughResources(StructurePrice price) {
        return structureSystem.hasEnoughResources(price, getCloudStorageEntity());
    }

    public void checkResources(StructurePrice price) {
        if (!hasEnoughResources(price))
            throw new GameException("Not enough resources to pay for: " + price.name());
    }

    public Map<ResourceType, Long> resourcesUnsafe() {
        return StructureComponent.mapper.get(getCloudStorageEntity()).resources;
    }

    @Override
    public void initialize(int seed) {
        getEngine().removeAllEntities(CloudStorageComponent.family);

        var cloudStorageEntity = entities.createPlayerEntity(Flags.CLOUD_STORAGE);
        cloudStorageEntity.add(new CloudStorageComponent());
        cloudStorageEntity.add(PositionComponent.tile(64, 64, PositionType.STATIC));
        cloudStorageEntity.add(NameComponent.named("Evil"));
        var inventory = new StructureControlImpl(cloudStorageEntity, networkModel, structureSystem);
        var inventoryComp = structureSystem.createComponent(cloudStorageEntity, inventory, StructureType.CLOUD_STORAGE, new CloudStorageStructureImpl(inventory));
        cloudStorageEntity.add(inventoryComp);

        cloudStorageEntity.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.EVIL_CORE));

        for (ResourceType value : ResourceType.values())
            structureSystem.putUnsafe(value, 500, cloudStorageEntity);

        getEngine().addEntity(cloudStorageEntity);
    }

}