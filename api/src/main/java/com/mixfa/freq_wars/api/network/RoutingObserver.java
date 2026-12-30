package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.utils.Utils;

/**
 * Side-effecting callback invoked after a packet is queued for delivery to a routed destination.
 */
@FunctionalInterface
public interface RoutingObserver {
    void onRouted(StructureControl source, StructureControl target, NetworkPacket packet);

    default String displayName() {
        return getClass().getSimpleName();
    }

    /** Records resource delivery recency in the active session's {@link DispatchHistory}. */
    static RoutingObserver recordDispatch() {
        return new RecordDispatch();
    }

    final class RecordDispatch implements RoutingObserver {
        @Override
        public void onRouted(StructureControl source, StructureControl target, NetworkPacket packet) {
            if (!(Utils.unwrapPacket(packet) instanceof ResourceToken token)) return;
            var history = DispatchHistory.current();
            if (history != null) {
                history.markDispatched(target.id(), token.resourceType());
            }
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof RecordDispatch;
        }

        @Override
        public int hashCode() {
            return RecordDispatch.class.hashCode();
        }

        @Override
        public String toString() {
            return "RecordDispatch[]";
        }

        @Override
        public String displayName() {
            return "Record dispatch history";
        }
    }
}
