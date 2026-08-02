package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;

import com.mixfa.freq_wars.api.model.control.NetworkStructureLevel;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.PortsImpl;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import lombok.AllArgsConstructor;

import java.util.*;


public class StructureComponent implements Component {
    public final StructureType type;
    public final Map<PacketReceivedHandler, Boolean> onTokenReceived;
    public final PortsImpl ports;
    public final List<NetworkStructData> data;
    public final StructureControlImpl structControl;
    public final Map<ResourceType, Long> resources;
    public NetworkStructureLevel level;

    public StructureComponent(
            StructureType type,
            StructureControlImpl structControl,
            PortsImpl ports,
            List<NetworkStructData> data,
            Map<ResourceType, Long> resources,
            Map<PacketReceivedHandler, Boolean> onTokenReceived,
            NetworkStructureLevel level,
            StructureSystem structureSystem
    ) {
        this.type = type;
        this.structControl = structControl;
        this.ports = ports;
        this.onTokenReceived = onTokenReceived;
        this.data = data;
        this.resources = resources;
        this.level = level;

        structureSystem.addToNetwork(structControl);
    }

    public StructureComponent(
            StructureType type,
            StructureControlImpl structControl,
            StructureSystem structureSystem
    ) {
        this(type, structControl,
                new PortsImpl(),
                new ArrayList<>(),
                new HashMap<>(),
                new HashMap<>(),
                NetworkStructureLevel.LEVEL_1,
                structureSystem);
    }

    public static final ComponentMapper<StructureComponent> mapper = ComponentMapper.getFor(StructureComponent.class);
}