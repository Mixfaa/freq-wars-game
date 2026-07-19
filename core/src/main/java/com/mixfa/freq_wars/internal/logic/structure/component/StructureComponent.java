package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureType;

import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.inventory.InventoryImpl;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;


public class StructureComponent implements Component {
    public final Structure structure;
    public final NetworkNodeImpl networkNode;
    public final StructureType type;
    public int inventoryId;
    public final InventoryImpl inventory;
    public EnumMap<ResourceType, Long> resources = new EnumMap<>(ResourceType.class);

    public StructureComponent(
            Structure structure,
            StructureType type,
            Entity entity,
            InventoryImpl inventory,
            InventorySystem inventorySystem
    ) {
        this.structure = structure;
        this.networkNode = inventorySystem.addToNetwork(entity);
        this.type = type;
        this.inventoryId = TokenTable.getInstance().makeInventoryId();
        this.inventory = inventory;
    }

    public static final ComponentMapper<StructureComponent> mapper = ComponentMapper.getFor(StructureComponent.class);
}
