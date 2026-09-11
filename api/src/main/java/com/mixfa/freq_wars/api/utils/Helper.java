package com.mixfa.freq_wars.api.utils;

import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.StructureControl;

public final class Helper {
    private Helper() {
    }

    public static <T extends Structure & PacketHandler> Structure addHandlerAndReturn(StructureControl structCtrl, T handler) {
        structCtrl.addPacketHandler(handler);
        return handler;
    }
}