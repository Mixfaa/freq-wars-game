package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.function.Consumer;

public interface Context {
    StructureControl control();

    boolean isSelfReceived();

    Consumer<NetworkPacket> sink();

    record ContextImpl(StructureControl control, Consumer<NetworkPacket> sink, boolean isSelfReceived) implements Context {
    }
}