package com.mixfa.freq_wars.internal.logic.wire.model;

import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

public interface TokenReceiveListener {
    void onTokenReceived(
            NetworkNodeImpl source,
            NetworkNodeImpl receiver,
            ResourceTokenImpl token,
            long flags
    );
}
