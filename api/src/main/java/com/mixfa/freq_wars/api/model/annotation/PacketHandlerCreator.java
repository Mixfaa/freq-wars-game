package com.mixfa.freq_wars.api.model.annotation;

import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.StructureControl;

@FunctionalInterface
public interface PacketHandlerCreator {
    PacketReceivedHandler create(StructureControl structControl);
}