package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.NetworkStructureLevel;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.wire.model.TransferRequest;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;


public class StructureComponent implements Component {
    public final StructureType type;

    public final StructureControlImpl structControl;
    public final Map<ResourceType, Long> resources;
    public final Map<ResourceType, Long> incoming = new EnumMap<>(ResourceType.class);
    public int inventoryLimit;
    public NetworkStructureLevel level;
    public final Structure impl;

    public float nodeLastSendTime;
    public transient boolean sentThisTick;
    public final Queue<TransferRequest> transferRequestQueue = new ArrayDeque<>();

    public StructureComponent(
            StructureType type,
            StructureControlImpl structControl,
            Map<ResourceType, Long> resources,
            NetworkStructureLevel level, Structure impl
    ) {
        this.type = type;
        this.structControl = structControl;
        this.resources = resources;
        this.level = level;
        this.impl = impl;
        this.inventoryLimit = switch (type) {
            case DATABASE -> 1_000_000;
            case CLOUD_STORAGE -> 100_000_000;
            default -> 10_000;
        };
    }

    public StructureComponent(
            StructureType type,
            StructureControlImpl structControl, Structure impl
    ) {
        this(type, structControl, new HashMap<>(), NetworkStructureLevel.LEVEL_1, impl);
    }

    public static final ComponentMapper<StructureComponent> mapper = ComponentMapper.getFor(StructureComponent.class);
}