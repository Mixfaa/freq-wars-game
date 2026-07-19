package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

public class TransferRequest implements Poolable {
    public NetworkNodeImpl src;
    public NetworkNodeImpl dst;
    public ResourceTokenImpl token;
    public long flags;

    public TransferRequest setup(
        NetworkNodeImpl src,
        NetworkNodeImpl dst,
        ResourceTokenImpl token,
        long flags
    ) {
        this.token = token;
        this.flags = flags;
        this.src = src;
        this.dst = dst;
        
        return this;
    }
    
    @Override
    public void reset() {
        
    }

}
