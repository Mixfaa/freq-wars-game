package com.mixfa.freq_wars.internal.logic.player;

import com.mixfa.freq_wars.internal.logic.events.GameEvents;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.mixfa.freq_wars.api.core.GameConstants.TILE_WIDTH;
import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTransferTest {
    private final GameEvents events = new GameEvents();
    private final StructureSystem structures = new StructureSystem(null, null, events);
    private final PlayerSystem player = new PlayerSystem(new EntityFactory(), structures, events);
    private final Entity target = new Entity();
    private StructureComponent stock;

    @BeforeEach
    void setup() {
        var engine = new Engine();
        engine.addSystem(player);
        player.initialize(0);
        var origin = PositionComponent.mapper.get(engine.getEntities().first());
        target.add(PositionComponent.entity(origin.x + TILE_WIDTH, origin.y));
        stock = new StructureComponent(StructureType.DATABASE, new StructureControlImpl(target, null, structures), null);
        target.add(stock);
        stock.resources.put(WIRE, 12L);
    }

    @Test
    void depositsRespectSpaceUsedByOtherResources() {
        player.takeResourcesFrom(target, WIRE, 8);
        assertEquals(8, player.carried(WIRE));
        stock.resources.put(PLATE, stock.inventoryLimit - 7L);
        assertThrows(GameException.class, () -> player.putResourcesTo(target, WIRE, 4));
        player.putResourcesTo(target, WIRE, 3);
        assertEquals(5, player.carried(WIRE));
        assertEquals(7, stock.resources.get(WIRE));
        assertEquals(0, stock.structControl.freeInventorySpace());
    }

    @Test
    void insufficientStockAndDistanceLeaveBothInventoriesIntact() {
        player.takeResourcesFrom(target, WIRE, 2);
        assertThrows(GameException.class, () -> player.takeResourcesFrom(target, WIRE, 11));
        assertThrows(GameException.class, () -> player.putResourcesTo(target, WIRE, 3));
        PositionComponent.mapper.get(target).x += 4 * TILE_WIDTH;
        assertFalse(player.inTransferRange(target));
        assertThrows(GameException.class, () -> player.takeResourcesFrom(target, WIRE, 1));
        assertThrows(GameException.class, () -> player.putResourcesTo(target, WIRE, 1));
        assertEquals(2, player.carried(WIRE));
        assertEquals(10, stock.resources.get(WIRE));
    }
}
