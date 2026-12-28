package com.mixfa.freq_wars.api.control;

public interface Ports<T> {
    /** Nodes this structure can send packets to (OUT or BOTH). */
    PortView<T> outputs();

    /** Nodes that can send packets to this structure (IN or BOTH). */
    PortView<T> inputs();

    /** All distinct connected neighbors regardless of direction (IN, OUT, or BOTH). */
    PortView<T> all();

    /** Direction of the link to {@code node}, or {@code null} if not connected. */
    PortDirection directionOf(T node);

    default boolean canSendTo(T node) {
        return outputs().contains(node);
    }

    default boolean canReceiveFrom(T node) {
        return inputs().contains(node);
    }

    default boolean isConnected(T node) {
        return all().contains(node);
    }

    boolean hasFreePorts();

    int maxPorts();
}
