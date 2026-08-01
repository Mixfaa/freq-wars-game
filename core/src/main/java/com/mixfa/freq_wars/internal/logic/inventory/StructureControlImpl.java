package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.control.*;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;

@Accessors(fluent = true)
public class StructureControlImpl implements StructureControl {
    public final Entity entity;
    private final StructureSystem structureSystem;
    public final Map<PacketReceivedHandler, Boolean> onTokenReceived = new HashMap<>();

    private final PortsImpl ports = new PortsImpl(this);
    private final List<NetworkStructData> data = new ArrayList<>();
    @Setter
    @Getter
    private int flags = 0;
    private final NetworkModel networkModel;
    private final int x;
    private final int y;

    public StructureControlImpl(Entity entity,
                                NetworkModel networkModel,
                                StructureSystem structureSystem) {
        this.entity = entity;
        this.structureSystem = structureSystem;
        this.networkModel = networkModel;

        var posCmp = PositionComponent.mapper.get(entity);
        this.x = posCmp.tilePosX();
        this.y = posCmp.tilePosY();
    }

    @Override
    public String name() {
        return NameComponent.mapper.get(entity()).name;
    }

    public void send(
            StructureControlImpl target,
            NetworkPacket packet,
            long flags
    ) {
        assert ports.contains(target);
        networkModel.send(this, target, packet, flags);
    }

    @Override
    public void send(NetworkPacket packet, StructureControl networkStructure, long flags) {
        this.send(
                Utils.castNetworkNode(networkStructure),
                packet,
                flags
        );
    }

    public void receive(
            StructureControlImpl source,
            NetworkPacket packet,
            long flags
    ) {
        assert ports.contains(source);


        var allSkipped = true;
        for (var entry : onTokenReceived.entrySet()) {
            var isEnabled = entry.getValue();
            if (!isEnabled) continue;

            var listener = entry.getKey();
            var result = listener.onPacketReceived(this, packet, source, flags);
            if (result == PacketReceivedResult.PROCESSED) {
                allSkipped = false;
                break;
            }
        }

        if (allSkipped) {
            if (packet instanceof ResourceToken token)
                this.putToken(token);
        }
    }


    @Override
    public boolean isCloudStorage() {
        return structureType() == StructureType.CLOUD_STORAGE;
    }

    @Override
    public boolean isHealthy() {
        var healthCmp = HealthComponent.mapper.get(entity());
        return healthCmp == null || healthCmp.isWorking();
    }

    @Override
    public StructureType structureType() {
        return StructureComponent.mapper.get(entity()).type;
    }

    @Override
    public NetworkStructureLevel structureLevel() {
        return StructureComponent.mapper.get(entity()).level;
    }

    @Override
    public PortsImpl ports() {
        return ports;
    }

    public Entity entity() {
        return entity;
    }

    @Override
    public List<NetworkStructData> data() {
        return data;
    }


    @Override
    public int id() {
        return StructureComponent.mapper.get(entity).inventoryId;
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
        onTokenReceived.put(listener, true);
    }

    @Override
    public void unsubscribeReceive(PacketReceivedHandler listener) {
        onTokenReceived.remove(listener);
    }
}