package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.HashMap;
import java.util.Map;

public class StructureControlImpl implements StructureControl {
    public final Entity entity;
    private final StructureSystem structureSystem;
    public final Map<PacketReceivedHandler, Boolean> onTokenReceived = new HashMap<>();

    public StructureControlImpl(Entity entity, StructureSystem structureSystem) {
        this.entity = entity;
        this.structureSystem = structureSystem;
    }

    @Override
    public long id() {
        return StructureComponent.mapper.get(entity).inventoryId;
    }

    @Override
    public NetworkNodeImpl getStructure() {
        return StructureComponent.mapper.get(entity).networkNode;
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
    public void send(NetworkPacket packet, NetworkStructure networkStructure, long flags) {
        structureSystem.sendPacket(
                entity,
                packet,
                Utils.castNetworkNode(networkStructure),
                flags
        );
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