package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

@RequiredArgsConstructor
public class PortsImpl implements Ports<NetworkNodeImpl> {
    private final NetworkNodeImpl thisNode;
    private final NetworkNodeImpl[] ports = new NetworkNodeImpl[10];

    @Override
    public int size() {
        int size = 0;
        for (NetworkNodeImpl port : ports)
            if (port != null)
                ++size;
        return size;
    }


    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean hasFreePorts() {
        return size() < ports.length;
    }

    private static void addPort(NetworkNodeImpl[] ports, NetworkNodeImpl node) {
        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == null) {
                ports[i] = node;
                return;
            }
        }
    }

    private static void removeNode(NetworkNodeImpl[] ports, NetworkNodeImpl node) {
        if (node == null) return;

        for (int i = 0; i < ports.length; i++) {
            var p = ports[i];
            if (p == node)
                ports[i] = null;
        }
    }


    @Override
    public void connect(NetworkNodeImpl node) {
        if (!hasFreePorts() || !node.ports().hasFreePorts())
            throw new GameException("No free ports");

        addPort(ports, node);
        addPort(node.ports().ports, thisNode);
    }

    @Override
    public void disconnect(NetworkNodeImpl node) {
        removeNode(ports, node);
        removeNode(node.ports().ports, thisNode);
    }

    @Override
    public boolean contains(NetworkNodeImpl node) {
        for (NetworkNodeImpl port : ports) {
            if (port == node)
                return true;
        }
        return false;
    }

    @Override
    public NetworkNodeImpl get(int index) {
        return ports[index];
    }

    @NotNull
    @Override
    public Iterator<NetworkNodeImpl> iterator() {
        return new Iterator<>() {

            private int index = 0;

            @Override
            public boolean hasNext() {
                while (index < ports.length && ports[index] == null) {
                    index++;
                }
                return index < ports.length;
            }

            @Override
            public NetworkNodeImpl next() {
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }
                return ports[index++];
            }
        };
    }
}