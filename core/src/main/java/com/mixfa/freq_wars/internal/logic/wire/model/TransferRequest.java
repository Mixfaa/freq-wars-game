package com.mixfa.freq_wars.internal.logic.wire.model;

import com.badlogic.gdx.utils.Pool.Poolable;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;

public class TransferRequest implements Poolable {
    public StructureControlImpl dst;
    public NetworkPacket packet;
    public long flags;
    private StructureComponent destination;
    private long reserved;

    void reserve(StructureComponent target, ResourceToken token) {
        destination = target;
        reserved = token.amount();
        target.incoming.merge(token.resourceType(), reserved, Long::sum);
    }

    void releaseReservation() {
        if (destination == null) return;
        var type = ((ResourceToken) packet).resourceType();
        destination.incoming.computeIfPresent(type, (_, total) -> total <= reserved ? null : total - reserved);
        destination = null;
    }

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
        dst = null;
        packet = null;
    }
}