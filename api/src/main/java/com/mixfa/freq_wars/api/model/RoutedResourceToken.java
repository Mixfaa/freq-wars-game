package com.mixfa.freq_wars.api.model;

import lombok.experimental.Delegate;

public record RoutedResourceToken(
    RoutingData routingData,
    @Delegate ResourceToken packet
) implements RoutedNetworkPacket<ResourceToken>, ResourceToken, Routed {

    @Override
    public ResourceToken networkPacket() {
        return packet();
    }
}
