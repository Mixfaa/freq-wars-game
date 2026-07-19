package com.mixfa.freq_wars.internal.logic.wire.model;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;

public interface NetworkPacketListener {
    void onPacketReceived(
            NetworkNodeImpl source,
            NetworkNodeImpl receiver,
            NetworkPacket packet,
            long flags
    );
}