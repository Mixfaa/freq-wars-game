package com.mixfa.freq_wars.internal.logic.events;

import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.network.StructureControl;
import java.util.List;

/** Explicit player-script messages and persistence diagnostics. */
@FunctionalInterface
public interface NotificationSink {
    void add(String title, String message, NotificationType type, List<RecoverableAction> actions);

    default void add(String title, String message, NotificationType type) {
        add(title, message, type, List.of());
    }

    default void addForStructure(StructureControl structure, String title, String message,
                                 NotificationType type, List<RecoverableAction> actions) {
        add(title, message, type, actions);
    }
}
