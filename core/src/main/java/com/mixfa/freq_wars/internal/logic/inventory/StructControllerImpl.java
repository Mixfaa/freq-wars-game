package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.StructController;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.PacketReceivedListener;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class StructControllerImpl implements StructController {
    public final Entity entity;
    private final StructureSystem structureSystem;
    public final Set<PacketReceivedListener> onTokenReceived = new HashSet<>();

    public StructControllerImpl(Entity entity, StructureSystem structureSystem) {
        this.entity = entity;
        this.structureSystem = structureSystem;
    }

    @Override
    public long id() {
        return StructureComponent.mapper.get(entity).inventoryId;
    }

    @Override
    public NetworkStructure getStructure() {
        return StructureComponent.mapper.get(entity).networkNode;
    }

    @Override
    public Map<ResourceType, Long> resources() {
        return structureSystem.resourcesOf(entity);
    }

    @Override
    public ResourceToken obtain(ResourceType type, long amount) {
        return structureSystem.obtain(type, amount, entity);
    }

    @Override
    public void release(ResourceToken t) {
        structureSystem.release(t, entity);
    }

    @Override
    public void send(ResourceToken token, NetworkStructure networkStructure, long flags) {
        structureSystem.sendToken(
                entity,
                Utils.castResourceToken(token),
                Utils.castNetworkNode(networkStructure),
                flags
        );
    }

    @Override
    public void subscribeReceive(PacketReceivedListener listener) {
        onTokenReceived.add(listener);
    }

    @Override
    public void unsubscribeReceive(PacketReceivedListener listener) {
        onTokenReceived.remove(listener);
    }
}