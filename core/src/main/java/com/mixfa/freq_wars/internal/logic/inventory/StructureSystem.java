package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdaterData;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Map;

public class StructureSystem extends EntitySystem {
    private final MapSystem mapSystem;

    public StructureSystem(MapSystem mapSystem, StructureUpdateSystem structureUpdate) {

        this.mapSystem = mapSystem;

        structureUpdate.registerUpdater(
                new StructureUpdaterData(
                        StructureComponent.mapper::has,
                        this::upgradeStructure,
                        StructurePrice.STRUCTURE_UPDATE
                )
        );
    }


    private void upgradeStructure(Entity ent) {
        var structCmp = StructureComponent.mapper.get(ent);
        structCmp.level = structCmp.level.nextLevel();
    }

    public StructureComponent createComponent(Entity ent,
                                              StructureControlImpl inventory,
                                              StructureType type,
                                              Structure impl) {
        assert inventory.entity == ent;
        return new StructureComponent(type, inventory, impl);
    }

    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var structCmp = StructureComponent.mapper.get(entity);
        if (structCmp == null)
            throw new GameException("Inventory not found for entity: " + entity);

        var inventoryId = Flags.extractId(entity.flags);
        var token = TokenTable.getInstance().createToken(type, inventoryId, amount);
        sendUnsafe(entity, token, structCmp.structControl, 0);
    }

    public void sendUnsafe(Entity target, NetworkPacket packet, StructureControlImpl source, long flags) {
        var inventory = StructureComponent.mapper.get(target);
        inventory.structControl.receive(source, packet, flags);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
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

        return true;
    }

    public ResourceToken obtain(ResourceType type, long amount, Entity entity) {
        var inventory = StructureComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = Flags.extractId(entity.flags);

        var currentAmount = resources.getOrDefault(type, 0L);
        if (currentAmount < amount)
            throw new GameException("Not enough resources");

        resources.put(type, currentAmount - amount);
        return TokenTable.getInstance().createToken(type, inventoryId, amount);
    }

    public void release(ResourceToken token, Entity entity) {
        Utils.checkToken(token);

        var structureCmp = StructureComponent.mapper.get(entity);

        var inventoryId = Flags.extractId(entity.flags);
        if (token.inventoryId() != inventoryId)
            throw new GameException("Token does not belong to this inventory");

        long totalSlots = 0;
        for (Long value : structureCmp.resources.values())
            totalSlots += value;

        if (structureCmp.inventoryLimit == totalSlots) {
            NotificationDisplay.instance.add("Resource burned", "Resource burned: " + token, NotificationType.BAD);
            token.consume();
            return;
        } else if ((token.amount() + totalSlots) > structureCmp.inventoryLimit) {
            // split
            var amountToBurn = (token.amount() + totalSlots) - structureCmp.inventoryLimit;
            token.drop(amountToBurn);
            NotificationDisplay.instance.add("Resource burned", "Resource burned: " + token.resourceType() + " Amount: " + amountToBurn, NotificationType.BAD);
        }

        if (!token.consumed()) {
            structureCmp.resources.merge(token.resourceType(), token.amount(), Long::sum);
            token.consume();
        }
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

        structCmp.structControl.send(transmitterStructCmp.structControl, packet, flags);
        return true;
    }
}