package com.mixfa.freq_wars.internal.logic.structure;

import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Map;
import java.util.Objects;

public class StructureSystem extends EntitySystem {
    private final MapSystem mapSystem;
    public final GameEvents events;
    private final TokenTable tokens;

    public StructureSystem(MapSystem mapSystem, TokenTable tokens, GameEvents events) {
        this.tokens = tokens;
        this.events = Objects.requireNonNull(events);
        this.mapSystem = mapSystem;
    }

    public StructureComponent createComponent(Entity ent,
                                              StructureControlImpl inventory,
                                              StructureType type,
                                              Structure impl) {
        assert inventory.entity == ent;
        StructureDefinition.of(type).attachCapabilities(ent);
        return new StructureComponent(type, inventory, impl);
    }

    private StructureComponent findStructCmpOrThrow(Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        if (structCmp == null)
            throw new GameException("Inventory not found for entity: " + entity);
        return structCmp;
    }

    public void putOrThrow(ResourceType type, long amount, Entity entity) {
        if (amount <= 0) return;
        var structCmp = findStructCmpOrThrow(entity);

        structCmp.resources.compute(type, (k, value) -> {
            value = Objects.requireNonNullElse(value, 0L);
            value += amount;

            return value > structCmp.inventoryLimit ? structCmp.inventoryLimit : value;
        });
    }

    public void sendOrThrow(ResourceType type, long amount, Entity entity) {
        if (amount <= 0) return;
        var structCmp = findStructCmpOrThrow(entity);

        var inventoryId = Flags.extractId(entity.flags);
        var token = tokens.createToken(type, inventoryId, amount);
        var produced = structCmp.type == StructureType.MINER || structCmp.type == StructureType.PROCESSOR
                ? new GameEvent.Produced(inventoryId, type, amount) : null;
        if (produced != null) LogComponent.mapper.get(entity).add(produced);
        sendOrThrow(entity, token, structCmp.structControl, 0);
        if (produced != null) events.publish(produced);
    }

    public void sendOrThrow(Entity target, NetworkPacket packet, StructureControlImpl source, long flags) {
        var inventory = StructureComponent.mapper.get(target);
        inventory.structControl.receive(source, packet, flags);
    }

    public void takeOrThrow(ResourceType type, long amount, Entity entity) {
        if (!tryTake(type, amount, entity))
            throw new GameException("Not enough resources");
    }

    public boolean tryTake(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availableAmount < amount)
            return false;

        inventory.resources.put(type, availableAmount - amount);
        return true;
    }

    /** Manually deletes up to {@code amount} of {@code type} from a structure's inventory (UI-only). */
    public long deleteResources(ResourceType type, long amount, Entity entity) {
        if (type == null || amount <= 0 || entity == null) return 0;
        var inventory = StructureComponent.mapper.get(entity);
        if (inventory == null) return 0;

        long available = inventory.resources.getOrDefault(type, 0L);
        if (available <= 0) return 0;

        long deleted = Math.min(available, amount);
        long remaining = available - deleted;
        if (remaining <= 0) inventory.resources.remove(type);
        else inventory.resources.put(type, remaining);
        return deleted;
    }

    /** Manually clears all resources from a structure's inventory (UI-only). */
    public void clearResources(Entity entity) {
        if (entity == null) return;
        var inventory = StructureComponent.mapper.get(entity);
        if (inventory != null) inventory.resources.clear();
    }


    public boolean hasEnoughResources(StructurePrice price, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : price.getCosts().entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        return true;
    }

    public boolean tryTakeMulti(Map<ResourceType, Long> costs, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var availableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            availableResources.compute(oreType, (_, value) -> value == null ? 0 : value - cost);
        }
        for (var entry : costs.entrySet()) {
            events.publish(new GameEvent.Spent(Flags.extractId(entity.flags), entry.getKey(), entry.getValue()));
        }

        return true;
    }

    public ResourceToken obtain(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = Flags.extractId(entity.flags);

        var currentAmount = resources.getOrDefault(type, 0L);
        if (currentAmount < amount)
            throw new GameException("Not enough resources");

        var token = tokens.createToken(type, inventoryId, amount);
        resources.put(type, currentAmount - amount);
        return token;
    }

    public void release(ResourceToken token, Entity entity) {
        Utils.checkToken(token);
        tokens.requireOwned(token);

        var structureCmp = StructureComponent.mapper.get(entity);

        var inventoryId = Flags.extractId(entity.flags);
        if (token.inventoryId() != inventoryId)
            throw new GameException("Token does not belong to this inventory");

        long stored = Math.min(token.amount(), structureCmp.structControl.freeInventorySpace());
        long burned = token.amount() - stored;
        if (burned > 0) {
            var event = new GameEvent.Burned(token.resourceType(), burned, entity);
            LogComponent.mapper.get(entity).add(event);
            events.publish(event);
        }
        if (stored > 0) structureCmp.resources.merge(token.resourceType(), stored, Long::sum);
        token.consume();
    }

    private static boolean isTransmitter(Entity entity) {
        return Flags.hasFlag(entity.flags, Flags.PLAYER_ENTITY) && TransmitterComponent.mapper.has(entity) && StructureComponent.mapper.has(entity);
    }

    public boolean trySendToTransmitter(Entity entity, NetworkPacket packet, long flags) {
        var structCmp = StructureComponent.mapper.get(entity);
        var posCmp = PositionComponent.mapper.get(entity);

        var transmitters = mapSystem.findStructuresAround(
            posCmp.tilePosX(), posCmp.tilePosY(),
            TransmitterComponent.RADIUS_TILES, true,
            StructureSystem::isTransmitter);

        if (transmitters.isEmpty()) return false;
        var transmitter = transmitters.iterator().next();

        var transmitterStructCmp = StructureComponent.mapper.get(transmitter);

        HealthComponent.checkWorking(entity);
        Utils.checkPacket(packet, Flags.extractId(entity.flags));

        structCmp.structControl.queueSend(transmitterStructCmp.structControl, packet, flags);
        return true;
    }
}
