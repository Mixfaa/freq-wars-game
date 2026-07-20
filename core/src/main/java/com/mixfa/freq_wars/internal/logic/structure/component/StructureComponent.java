package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureType;

import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;

import java.util.EnumMap;


public class StructureComponent implements Component {
    public final Structure structure;
    public final NetworkNodeImpl networkNode;
    public final StructureType type;
    public int inventoryId;
    public final StructureControlImpl structControl;
    public EnumMap<ResourceType, Long> resources = new EnumMap<>(ResourceType.class);

    public StructureComponent(
            Structure structure,
            StructureType type,
            Entity entity,
            StructureControlImpl structControl,
            StructureSystem structureSystem
    ) {
        this.structure = structure;
        this.networkNode = structureSystem.addToNetwork(entity);
        this.type = type;
        this.inventoryId = TokenTable.getInstance().makeInventoryId();
        this.structControl = structControl;
    }

    public static final ComponentMapper<StructureComponent> mapper = ComponentMapper.getFor(StructureComponent.class);
}