package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;

public class TransferRequest implements Poolable {
    public StructureControlImpl src;
    public StructureControlImpl dst;
    public NetworkPacket packet;
    public long flags;

    public TransferRequest setup(
            StructureControlImpl src,
            StructureControlImpl dst,
            NetworkPacket packet,
            long flags
    ) {
        this.packet = packet;
        this.flags = flags;
        this.src = src;
        this.dst = dst;

        return this;
    }

    @Override
    public void reset() {

    }
}