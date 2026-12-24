package com.mixfa.freq_wars.internal.logic.inventory;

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

    private final PortsImpl ports;
    private PacketHandlerWrapper<?>[] packetHandlers;
    private final Set<NetworkStructData> data;

    private transient final LazyConstant<Map<ResourceType, Long>> resourcesUnmodifiableMap = LazyConstant.of(this::getResourcesUnmodidiableMap);
    @Getter
    private int flags = 0;
    private final int x;
    private final int y;
    @Getter
    private final NetworkModel networkModel;
    private final StructureSystem structureSystem;

    public StructureControlImpl(Entity entity, NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.data = new LinkedHashSet<>();
        this.ports = new PortsImpl();
        this.packetHandlers = new PacketHandlerWrapper[0];
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    public StructureControlImpl(Entity entity,
                                PortsImpl ports,
                                PacketHandlerWrapper[] packetHandlers,
                                List<NetworkStructData> data,
                                NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.data = new LinkedHashSet<>(data);
        this.packetHandlers = Arrays.copyOf(packetHandlers, packetHandlers.length);
        this.ports = ports;
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    private Map<ResourceType, Long> getResourcesUnmodidiableMap() {
        return Collections.unmodifiableMap(StructureComponent.mapper.get(entity).resources);
    }

    public StructureComponent structureComponent() {
        return StructureComponent.mapper.get(entity);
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
        return data;
    }

    @Override
    public PacketHandlerWrapper<?>[] packetHandlers() {
        return packetHandlers;
    }

    @Override
    public <T extends PacketHandler> PacketHandlerWrapper<T> addPacketHandler(T packetHandler) {
        var wrapper = new PacketHandlerWrapper<>(packetHandler);

        var copy = new PacketHandlerWrapper[packetHandlers.length + 1];
        System.arraycopy(packetHandlers, 0, copy, 0, packetHandlers.length);
        copy[packetHandlers.length] = wrapper;

        this.packetHandlers = copy;
        return wrapper;
    }

    @Override
    public void queueSend(StructureControl dst, NetworkPacket packet, long flags) {
        var target = Utils.castNetworkNode(dst);

        assert ports().contains(target);
        networkModel.queueSend(this, target, packet, flags);
    }

    public void receive(
        StructureControlImpl source,
        NetworkPacket packet,
        long flags
    ) {
        // Radar events are delivered to the originating structure.
        assert source == null || source == this || ports().contains(source);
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
