package com.mixfa.freq_wars.api.model;

public interface WrappedNetworkPacket<T extends NetworkPacket> extends NetworkPacket {
    T networkPacket();
}
