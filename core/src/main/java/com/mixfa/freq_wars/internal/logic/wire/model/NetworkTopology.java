package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.control.PortDirection;
import com.mixfa.freq_wars.api.nsdata.ConnectionsDependent;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

/** Manages directed and bidirectional port links between network structures. */
public final class NetworkTopology {
    private NetworkTopology() {
    }

    public static void connectAdjacent(MapSystem mapSystem, GameEvent.StructureBuilt event) {
        if (mapSystem == null) return;
        var builtControl = StructureComponent.mapper.get(event.entity()).structControl;
        var neighbors = mapSystem.findStructuresAround(event.x(), event.y(), 1, false, StructureComponent.mapper::has);
        for (Entity neighbor : neighbors) {
            if (neighbor == event.entity()) continue;
            connectNodes(builtControl, StructureComponent.mapper.get(neighbor).structControl);
        }
    }

    public static void connectOneWay(StructureControlImpl src, StructureControlImpl dst) {
        if (src.entity == dst.entity) throw new GameException("Select two different entities");
        if (src.ports().canSendTo(dst)) throw new GameException("Already connected");
        if (!src.ports().canConnect(dst) || !dst.ports().canConnect(src)) throw new GameException("No free ports");
        src.ports().connect(dst, PortDirection.OUT);
        dst.ports().connect(src, PortDirection.IN);
        src.networkModel().getEvents().publish(new GameEvent.StructureConnected(src.id(), dst.id()));
    }

    public static void connectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        if (node1.entity == node2.entity) throw new GameException("Select two different entities");
        boolean has1to2 = node1.ports().canSendTo(node2);
        boolean has2to1 = node2.ports().canSendTo(node1);
        if (has1to2 && has2to1) throw new GameException("Already connected");
        if (!node1.ports().canConnect(node2) || !node2.ports().canConnect(node1)) throw new GameException("No free ports");
        if (!has1to2) {
            node1.ports().connect(node2, PortDirection.OUT);
            node2.ports().connect(node1, PortDirection.IN);
            node1.networkModel().getEvents().publish(new GameEvent.StructureConnected(node1.id(), node2.id()));
        }
        if (!has2to1) {
            node2.ports().connect(node1, PortDirection.OUT);
            node1.ports().connect(node2, PortDirection.IN);
            node1.networkModel().getEvents().publish(new GameEvent.StructureConnected(node2.id(), node1.id()));
        }
    }

    public static void disconnectOneWay(StructureControlImpl src, StructureControlImpl dst) {
        if (!src.ports().canSendTo(dst)) return;
        src.ports().disconnect(dst, PortDirection.OUT);
        dst.ports().disconnect(src, PortDirection.IN);
        updateConnections(src);
        src.networkModel().getEvents().publish(new GameEvent.StructureDisconnected(src.id(), dst.id()));
    }

    public static void disconnectNodes(StructureControlImpl node1, StructureControlImpl node2) {
        disconnectOneWay(node1, node2);
        disconnectOneWay(node2, node1);
    }

    public static void disconnectAll(StructureControlImpl node) {
        while (!node.ports().all().isEmpty()) {
            disconnectNodes(node, node.ports().all().get(0));
        }
    }

    private static void updateConnections(StructureControlImpl port) {
        var outputs = port.ports().outputs();
        var connectedPorts = new int[outputs.size()];
        int i = 0;
        for (var connection : outputs) connectedPorts[i++] = connection.id();

        for (NetworkStructData data : port.data()) {
            if (data instanceof ConnectionsDependent cd) cd.updateConnections(connectedPorts);
        }
    }
}
