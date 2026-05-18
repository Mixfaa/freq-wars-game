package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.utils.Pools;
import lombok.AllArgsConstructor;

import java.util.EnumMap;

@AllArgsConstructor
public class InventoryComponent implements Component {
    public int inventoryId;
    public EnumMap<ResourceType, Long> resources = new EnumMap<>(ResourceType.class);

    public InventoryComponent() {
        this.inventoryId = Pools.randomInt();
    }

    public static final ComponentMapper<InventoryComponent> mapper = ComponentMapper.getFor(InventoryComponent.class);
}
