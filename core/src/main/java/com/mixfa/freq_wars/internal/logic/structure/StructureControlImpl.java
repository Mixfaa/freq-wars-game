package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.*;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.impl.PortsImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.PacketDispatcher;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;

@Accessors(fluent = true)
@Setter
@AllArgsConstructor
public class StructureControlImpl implements StructureControl {
    public final Entity entity;
    private StructureSettings structureSettings = new StructureSettings();
    private final PortsImpl ports;

    private transient final LazyConstant<Map<ResourceType, Long>> resourcesUnmodifiableMap = LazyConstant.of(this::getResourcesUnmodifiableMap);
    @Getter
    private int flags = 0;
    private final int x;
    private final int y;
    @Getter
    private final NetworkModel networkModel;
    private final StructureSystem structureSystem;

    public StructureControlImpl(Entity entity, NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.ports = new PortsImpl();
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    public StructureControlImpl(Entity entity,
                                PortsImpl ports,
                                StructureSettings structureSettings,
                                NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.ports = ports;
        this.structureSettings = structureSettings;
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    private Map<ResourceType, Long> getResourcesUnmodifiableMap() {
        return Collections.unmodifiableMap(StructureComponent.mapper.get(entity).resources);
    }

    public StructureComponent structureComponent() {
        return StructureComponent.mapper.get(entity);
    }

    public StructureSettings structureSettings() {
        return structureSettings;
    }

    public boolean shareSettingsFrom(StructureControlImpl source) {
        if (source == null || structureSettings == source.structureSettings) return false;
        structureSettings = source.structureSettings;
        return true;
    }

    public boolean sharesSettingsWith(StructureControlImpl other) {
        return other != null && structureSettings == other.structureSettings;
    }

    /** Detaches this node from any shared settings group by cloning its current settings. */
    public void detachSettings() {
        structureSettings = structureSettings.copyFor(id());
    }

    @Override
    public String name() {
        return NameComponent.mapper.get(entity).name;
    }

    @Override
    public PortsImpl ports() {
        return ports;
    }

    @Override
    public Set<NetworkStructData> data() {
        return structureSettings.data();
    }

    @Override
    public PacketHandlerWrapper<?>[] packetHandlers() {
        return structureSettings.packetHandlers();
    }

    public void packetHandlers(PacketHandlerWrapper<?>[] packetHandlers) {
        structureSettings.packetHandlers(packetHandlers);
    }

    @Override
    public <T extends PacketHandler> PacketHandlerWrapper<T> addPacketHandler(T packetHandler) {
        return structureSettings.addPacketHandler(packetHandler);
    }

    @Override
    public void queueSend(StructureControl dst, NetworkPacket packet, long flags) {
        var target = Utils.castNetworkNode(dst);

        assert ports().canSendTo(target);
        networkModel.queueSend(this, target, packet, flags);
    }

    public void receive(
        StructureControlImpl source,
        NetworkPacket packet,
        long flags
    ) {
        // Radar events are delivered to the originating structure.
        assert source == null || source == this || ports().canReceiveFrom(source);
        PacketDispatcher.dispatch(packet, this, source, flags);
    }

    @Override
    public boolean isCloudStorage() {
        return structureType() == StructureType.CLOUD_STORAGE;
    }

    @Override
    public boolean isEnabled() {
        return Utils.isControlUnitEnabled(entity);
    }

    @Override
    public boolean isHealthy() {
        var healthCmp = HealthComponent.mapper.get(entity);
        return healthCmp == null || healthCmp.isWorking();
    }

    @Override
    public StructureType structureType() {
        return StructureComponent.mapper.get(entity).type;
    }

    @Override
    public NetworkStructureLevel structureLevel() {
        return StructureComponent.mapper.get(entity).level;
    }

    public Entity entity() {
        return entity;
    }

    @Override
    public int id() {
        return Flags.extractId(entity.flags);
    }

    @Override
    public int x() {
        return x;
    }

    @Override
    public int y() {
        return y;
    }

    @Override
    public Map<ResourceType, Long> resources() {
        return resourcesUnmodifiableMap.get();
    }

    @Override
    public long freeInventorySpace() {
        long remaining = structureComponent().inventoryLimit;
        for (long amount : resources().values()) remaining -= amount;
        return Math.max(0, remaining);
    }

    @Override
    public long incomingAmount(ResourceType type) {
        return networkModel == null ? 0L : networkModel.incomingAmount(id(), type);
    }

    @Override
    public long totalIncomingAmount() {
        return networkModel == null ? 0L : networkModel.totalIncomingAmount(id());
    }

    @Override
    public ResourceToken obtainToken(ResourceType type, long amount) {
        return structureSystem.obtain(type, amount, entity);
    }

    @Override
    public void putToken(ResourceToken t) {
        structureSystem.release(t, entity);
    }

    @Override
    public boolean trySendToTransmitter(NetworkPacket packet, long flags) {
        return structureSystem.trySendToTransmitter(entity, packet, flags);
    }
}
