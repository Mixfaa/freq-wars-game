package com.mixfa.freq_wars.internal.logic.inventory;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.inventory.component.InventoryComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.wire.OpticFiberSystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Collections;
import java.util.Map;

public class InventorySystem extends EntitySystem implements EntityListener {
    private static final long INVENTORY_LIMT = 100_000;
    private final MapSystem mapSystem;
    private final OpticFiberSystem opticFiberSystem;
    private static final Family family = Family.all(InventoryComponent.class).get();

    public InventorySystem(MapSystem mapSystem, OpticFiberSystem opticFiberSystem) {
        this.mapSystem = mapSystem;
        this.opticFiberSystem = opticFiberSystem;
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity removedEntity) {
        for (Entity ent : getEngine().getEntitiesFor(family)) {
            var inventory = ent.getComponent(InventoryComponent.class);
            var iter = inventory.inventory.instantTransfers.entrySet().iterator();
            while (iter.hasNext()) {
                var entry = iter.next();
                var v = entry.getValue();

                if (v.target() == removedEntity)
                    iter.remove();
            }
        }
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(this);
    }

    public Map<ResourceType, Long> resourcesOf(Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        return Collections.unmodifiableMap(inventory.resources);
    }

    private void onResourceAdded(InventoryComponent inventoryComponent, ResourceType type, long amount) {
        var instTrasfer = inventoryComponent.inventory.instantTransfers.get(type);
        if (instTrasfer != null) {
            var targetEnt = instTrasfer.target();
            this.putUnsafe(
                    type,
                    amount,
                    targetEnt);
        } else
            inventoryComponent.inventory.onResourcesAdded.forEach(consumer -> consumer.accept(inventoryComponent.inventory, type, amount));
    }

    public void sendToNearestTransmitter(InventoryImpl inv, ResourceType type, long amount, long flags) {
        tryTakeUnsafe(type, amount, inv.entity);
        opticFiberSystem.sendToNearestTransmitter(inv.entity, type, amount, flags);
    }

    // todo: add on backpressure
    public void putUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        inventory.resources.merge(type, amount, Long::sum);

        onResourceAdded(inventory, type, amount);
    }

    public void tryTakeUnsafe(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var availiableAmount = inventory.resources.getOrDefault(type, 0L);
        if (availiableAmount < amount)
            throw new GameException("Not enough resources");

        inventory.resources.put(type, availiableAmount - amount);
    }

    public boolean tryTakeUnsafe(Map<ResourceType, Long> costs, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var availiableResources = inventory.resources;

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            if (availiableResources.getOrDefault(oreType, 0L) < cost)
                return false;
        }

        for (Map.Entry<ResourceType, Long> costEntry : costs.entrySet()) {
            var oreType = costEntry.getKey();
            var cost = costEntry.getValue();

            availiableResources.compute(oreType, (_, value) -> value == null ? 0 : value - cost);
        }

        return true;
    }

    public ResourceToken obtain(ResourceType type, long amount, Entity entity) {
        var inventory = InventoryComponent.mapper.get(entity);
        var resources = inventory.resources;
        var inventoryId = inventory.inventoryId;

        var currentAmount = resources.getOrDefault(type, 0L);
        if (currentAmount < amount)
            throw new GameException("Not enough resources");

        return TokenTable.getInstance()
                .createToken(type, inventoryId, amount);
    }

    public void release(ResourceToken token, Entity entity) {
        if (token == null)
            return;
        var inventory = InventoryComponent.mapper.get(entity);
        var inventoryId = inventory.inventoryId;

        if (token.inventoryId() != inventoryId)
            throw new GameException("Token does not belong to this inventory");

        token.consume();
    }

    public void addInstantTransfer(ResourceType type, Entity source, Entity dest) {
        if (source == null)
            throw new GameException("Source entity is null");
        if (dest == null)
            throw new GameException("Destination entity is null");

        var sourceInv = InventoryComponent.mapper.get(source);
        if (sourceInv == null)
            return;
        var sourcePosComp = PositionComponent.mapper.get(source);
        if (sourcePosComp == null)
            return;

        var sourcePosX = sourcePosComp.tilePosX();
        var sourcePosY = sourcePosComp.tilePosY();

        var targetPosComp = PositionComponent.mapper.get(dest);
        if (targetPosComp == null)
            return;

        var destPosX = targetPosComp.tilePosX();
        var destPosY = targetPosComp.tilePosY();

        if (!Utils.isInOneTileRadius(sourcePosX, sourcePosY, destPosX, destPosY))
            throw new GameException("Structures are not in one tile radius");

        var inventory = InventoryComponent.mapper.get(source);

        inventory.inventory.instantTransfers.put(type, new InstantTransferData(dest));
    }

    public void addInstantTransfer(ResourceType type, Entity source, Structure dest) {
        var destEnt = mapSystem.findEntity(dest);
        if (destEnt == null)
            return;

        addInstantTransfer(type, source, destEnt);
    }

    public InventoryComponent createComponent(Entity entity) {
        return new InventoryComponent(entity, this);
    }
}
