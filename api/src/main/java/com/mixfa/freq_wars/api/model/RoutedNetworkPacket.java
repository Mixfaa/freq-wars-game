package com.mixfa.freq_wars.api.model;

public interface RoutedNetworkPacket<T extends NetworkPacket> extends WrappedNetworkPacket<T>, Routed {
    T packet();

    record Impl<T extends NetworkPacket>(
        RoutingData routingData,
        T packet
    ) implements RoutedNetworkPacket<T> {
        public Impl {
            if (packet instanceof ResourceToken)
                throw new IllegalArgumentException("Use RoutedResourceToken for resource shipments");
        }

        @Override
        public T networkPacket() {
            return packet;
        }
    }
}
