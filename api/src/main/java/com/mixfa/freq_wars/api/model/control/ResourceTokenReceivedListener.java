package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.ResourceToken;

public interface ResourceTokenReceivedListener {
    void onResourceReceived(Inventory inventory, ResourceToken token, NetworkStructure source, long flags);
}
