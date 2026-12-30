package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class StructureDeleteResourcesTest {
    @Test
    void deletesPartialFullAndClearsResourcesWithoutEmittingEvents() {
        var events = new GameEvents();
        var emitted = new ArrayList<GameEvent>();
        events.subscribe(GameEvent.Burned.class, emitted::add);
        events.subscribe(GameEvent.Spent.class, emitted::add);
        var system = new StructureSystem(null, new TokenTable(), events);

        var entity = new Entity();
        entity.add(PositionComponent.tile(10, 10, PositionType.STATIC));
        var control = new StructureControlImpl(entity, null, system);
        var comp = new StructureComponent(StructureType.DATABASE, control, null);
        entity.add(comp);

        system.putOrThrow(ResourceType.HARDWARE_SCRAP, 100, entity);
        system.putOrThrow(ResourceType.WIRE, 40, entity);
        long limit = comp.inventoryLimit;
        assertEquals(limit - 140, control.freeInventorySpace());

        assertEquals(30, system.deleteResources(ResourceType.HARDWARE_SCRAP, 30, entity));
        assertEquals(70L, comp.resources.get(ResourceType.HARDWARE_SCRAP));
        assertEquals(40L, comp.resources.get(ResourceType.WIRE));
        assertEquals(limit - 110, control.freeInventorySpace());

        // Deleting more than available clamps to remaining and removes key.
        assertEquals(70, system.deleteResources(ResourceType.HARDWARE_SCRAP, 500, entity));
        assertFalse(comp.resources.containsKey(ResourceType.HARDWARE_SCRAP));
        assertEquals(40L, comp.resources.get(ResourceType.WIRE));
        assertEquals(limit - 40, control.freeInventorySpace());

        // Zero, negative, missing resource, or null inputs are safe no-ops.
        assertEquals(0, system.deleteResources(ResourceType.WIRE, 0, entity));
        assertEquals(0, system.deleteResources(ResourceType.WIRE, -5, entity));
        assertEquals(0, system.deleteResources(ResourceType.METADATA, 10, entity));
        assertEquals(0, system.deleteResources(null, 10, entity));
        assertEquals(0, system.deleteResources(ResourceType.WIRE, 10, null));
        assertEquals(40L, comp.resources.get(ResourceType.WIRE));

        system.clearResources(entity);
        assertTrue(comp.resources.isEmpty());
        assertEquals(limit, control.freeInventorySpace());
        assertTrue(emitted.isEmpty(), "Manual deletion should not emit production/burn/spend events");
    }

    @Test
    void playerApiDoesNotExposeDeleteOrClearMethods() {
        var publicApiNames = Arrays.stream(StructureControl.class.getMethods())
            .map(m -> m.getName().toLowerCase())
            .toList();
        assertTrue(publicApiNames.stream().noneMatch(n -> n.contains("delete") || n.contains("clear") || n.contains("discard")));
    }
}
