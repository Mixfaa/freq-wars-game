package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Accessors(fluent = true)
@Setter
@AllArgsConstructor
public class StructureControlImpl implements StructureControl {
    public final Entity entity;

    private final Map<PacketReceivedHandler, Boolean> onTokenReceived;
    private final PortsImpl ports;
    private final List<NetworkStructData> data;

    @Getter
    private int flags = 0;
    private final int x;
    private final int y;
    private final NetworkModel networkModel;
    private final StructureSystem structureSystem;

    public StructureControlImpl(Entity entity,
                                NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.onTokenReceived = new HashMap<>();
        this.data = new ArrayList<>();
        this.ports = new PortsImpl();
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    public StructureControlImpl(Entity entity,
                                Map<PacketReceivedHandler, Boolean> onTokenReceived,
                                PortsImpl ports,
                                List<NetworkStructData> data,
                                NetworkModel networkModel, StructureSystem structureSystem) {
        this.entity = entity;
        this.onTokenReceived = onTokenReceived;
        this.data = data;
        this.ports = ports;
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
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
    public List<NetworkStructData> data() {
        return data;
    }

    public Map<PacketReceivedHandler, Boolean> onTokenReceived() {
        return onTokenReceived;
    }

    @Override
    public void send(StructureControl networkStructure, NetworkPacket packet, long flags) {
        var target = Utils.castNetworkNode(networkStructure);

        assert ports().contains(target);
        networkModel.send(this, target, packet, flags);
    }

    public void receive(
            StructureControlImpl source,
            NetworkPacket packet,
            long flags
    ) {
        assert ports().contains(source);

        var allSkipped = true;
        for (var entry : onTokenReceived().entrySet()) {
            var isEnabled = entry.getValue();
            if (!isEnabled) continue;

            var listener = entry.getKey();
            var result = listener.onPacketReceived(this, packet, source, flags);
            if (result == PacketReceivedResult.PROCESSED) {
                allSkipped = false;
                break;
            }
        }

        if (allSkipped && packet instanceof ResourceToken token)
            this.putToken(token);
    }

    @Override
    public boolean isCloudStorage() {
        return structureType() == StructureType.CLOUD_STORAGE;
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
        return structureSystem.resourcesOf(entity);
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

    @Override
    public void subscribeReceive(PacketReceivedHandler listener) {
        onTokenReceived().put(listener, true);
    }

    @Override
    public void unsubscribeReceive(PacketReceivedHandler listener) {
        onTokenReceived().remove(listener);
    }
}