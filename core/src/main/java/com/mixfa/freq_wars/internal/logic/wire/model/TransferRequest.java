package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;

public class TransferRequest implements Poolable {
    public StructureControlImpl dst;
    public NetworkPacket packet;
    public long flags;
    public int inFlightTargetId;
    public ResourceType inFlightResource;
    public long inFlightAmount;

    public TransferRequest setup(
            StructureControlImpl dst,
            NetworkPacket packet,
            long flags
    ) {
        this.packet = packet;
        this.flags = flags;
        this.dst = dst;
        this.inFlightTargetId = 0;
        this.inFlightResource = null;
        this.inFlightAmount = 0;

        return this;
    }

    public void trackInFlight(int targetId, ResourceType resource, long amount) {
        this.inFlightTargetId = targetId;
        this.inFlightResource = resource;
        this.inFlightAmount = amount;
    }

    @Override
    public void reset() {
        this.dst = null;
        this.packet = null;
        this.flags = 0;
        this.inFlightTargetId = 0;
        this.inFlightResource = null;
        this.inFlightAmount = 0;
    }
}
