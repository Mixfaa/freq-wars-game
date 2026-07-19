package com.mixfa.freq_wars.api.model.control;

public interface PacketReceivedListener {
    void onResourceReceived(StructController structController, NetworkPacket packet, NetworkStructure source, long flags);
}