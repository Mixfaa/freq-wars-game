package com.mixfa.freq_wars.api.logic;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.network.StructureControl;

import java.util.function.Consumer;

public interface Context {
    StructureControl control();

    boolean isSelfReceived();

    Consumer<NetworkPacket> sink();

    record ContextImpl(StructureControl control, Consumer<NetworkPacket> sink, boolean isSelfReceived) implements Context {
    }
}