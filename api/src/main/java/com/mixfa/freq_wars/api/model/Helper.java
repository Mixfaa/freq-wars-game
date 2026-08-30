package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.PacketHandler;
import com.mixfa.freq_wars.api.model.control.StructureControl;

public final class Helper {
    private Helper() {
    }

    public static <T extends Structure & PacketHandler> Structure addHandlerAndReturn(StructureControl structCtrl, T handler) {
        structCtrl.addPacketHandler(handler);
        return handler;
    }
}