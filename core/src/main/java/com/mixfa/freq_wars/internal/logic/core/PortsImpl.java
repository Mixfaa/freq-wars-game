package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNodeImpl;

import java.util.Iterator;

public class PortsImpl implements Ports<NetworkNodeImpl> {
    private final NetworkNodeImpl thisStructure;
    private final NetworkNodeImpl[] ports = new NetworkNodeImpl[6];

    public PortsImpl(NetworkNodeImpl thisStructure) {
        this.thisStructure = thisStructure;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= ports.length)
            throw new GameException("Port index is out of range [0, 6]: Port requested: " + index);
    }

    public int size() {
        return ports.length;
    }

    public boolean isEmpty() {
        for (NetworkStructure port : ports)
            if (port == null) return false;
        return true;
    }

    public boolean hasFreePorts() {
        for (NetworkStructure port : ports)
            if (port == null)
                return true;
        return false;
    }

    public NetworkStructure get(int index) {
        checkIndex(index);
        return ports[index];
    }

    private static void connect(NetworkStructure[] ports, NetworkStructure struct) {
        for (int i = 0; i < ports.length; i++) {
            var port = ports[i];
            if (port != null) continue;

            ports[i] = struct;
            break;
        }
    }

    private static void disconnect(NetworkStructure[] ports, NetworkStructure struct) {
        for (int i = 0; i < ports.length; i++) {
            var port = ports[i];
            if (port == struct) {
                ports[i] = null;
                return;
            }
        }
    }

    public void crossConnect(NetworkNodeImpl struct) {
        if (!hasFreePorts() || !struct.ports().hasFreePorts())
            throw new GameException("All ports used");

        connect(ports, struct);
        connect(struct.ports().ports, thisStructure);
    }

    public void crossDisconnect(NetworkNodeImpl struct) {
        disconnect(ports, struct);
        disconnect(struct.ports().ports, thisStructure);
    }

    @Override
    public boolean contains(NetworkStructure struct) {
        for (NetworkStructure port : ports)
            if (port == struct)
                return true;
        return false;
    }

    @Override
    public Iterator<NetworkNodeImpl> iterator() {
        return new Iterator<NetworkNodeImpl>() {

            private int index = 0;

            @Override
            public boolean hasNext() {
                // Прокручиваем индекс вперед, пока элементы равны null
                while (index < ports.length && ports[index] == null) {
                    index++;
                }
                // Если после прокрутки индекс все еще меньше длины массива,
                // значит мы нашли не-null элемент
                return index < ports.length;
            }

            @Override
            public NetworkNodeImpl next() {
                // Вызов hasNext() здесь гарантирует, что index сдвинется
                // на ближайший не-null элемент (если мы еще не там)
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }

                // Возвращаем найденный элемент и сдвигаем индекс,
                // чтобы на следующей итерации начать поиск дальше
                return ports[index++];
            }
        };
    }
}