package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.google.common.graph.Network;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;

import java.awt.event.WindowStateListener;

public class TransferRequest implements Poolable {
    public StructureControlImpl dst;
    public NetworkPacket packet;
    public long flags;

    public TransferRequest setup(
            StructureControlImpl dst,
            NetworkPacket packet,
            long flags
    ) {
        this.packet = packet;
        this.flags = flags;
        this.dst = dst;

        return this;
    }

    @Override
    public void reset() {

    }
}
