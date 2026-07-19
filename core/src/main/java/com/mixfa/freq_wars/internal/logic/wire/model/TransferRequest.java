package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

public class TransferRequest implements Poolable {
    public NetworkNodeImpl src;
    public NetworkNodeImpl dst;
    public NetworkPacket packet;
    public long flags;

    public TransferRequest setup(
        NetworkNodeImpl src,
        NetworkNodeImpl dst,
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