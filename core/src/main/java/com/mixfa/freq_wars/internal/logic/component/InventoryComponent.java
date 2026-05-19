package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.model.InventoryImpl;
import com.mixfa.freq_wars.internal.logic.system.InventorySystem;
import com.mixfa.freq_wars.internal.utils.Pools;

import java.util.EnumMap;

public class InventoryComponent implements Component {
    public int inventoryId;
    public final InventoryImpl inventory;
    public EnumMap<ResourceType, Long> resources = new EnumMap<>(ResourceType.class);

    public InventoryComponent(Entity entity, InventorySystem inventorySystem) {
        this.inventoryId = Pools.randomInt();
        this.inventory = new InventoryImpl(entity, inventorySystem);
    }

    public static final ComponentMapper<InventoryComponent> mapper = ComponentMapper.getFor(InventoryComponent.class);
}
