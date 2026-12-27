package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NotificationDisplay implements NotificationSink {
    private List<GameEvents.Subscription> eventSubscriptions = List.of();

    public void bind(GameEvents events) {
        unbind();
        eventSubscriptions = List.of(
            events.subscribe(GameEvent.Burned.class, e -> add("Resource burned",
                e.resource() + "   " + e.amount(), NotificationType.BAD)),
            events.subscribe(GameEvent.Researched.class, e -> add("Research complete",
                e.topic().title + " / " + e.topic().unlocks, NotificationType.GOOD)),
            events.subscribe(GameEvent.ProjectAdvanced.class, e -> {
                if (e.phase() == Phase.COMPLETE)
                    add("Victory", "Ascension complete. Your network is free. Keep building!", NotificationType.GOOD);
                else add("Project Ascension", e.phase().title, NotificationType.GOOD);
            }),
            events.subscribe(GameEvent.UploadInterrupted.class, e -> add("Upload interrupted",
                e.reason() + ". Relaunch from Project Ascension.", NotificationType.BAD)),
            events.subscribe(GameEvent.ExceptionOccurred.class, e -> {
                add("Exception occurred!", e.ex().getMessage(), NotificationType.BAD);

                if (e.entity().isEmpty()) return;
                var logCmp = LogComponent.mapper.get(e.entity().get());
                if (logCmp == null) return;

                logCmp.add(e);
            })
        );
    }

    public void unbind() {
        eventSubscriptions.forEach(GameEvents.Subscription::close);
        eventSubscriptions = List.of();
    }

    public static final float DEFAULT_TIME = 3.5f;

    // Repeated warnings may supply a fresh callback every tick.
    private record Key(String title, String message, NotificationType type) {
    }

    private record Notice(List<RecoverableAction> actions, float expires) {
    }

    private final Map<Key, Notice> notifications = new LinkedHashMap<>();
    private float elapsed;

    public void add(String title, String message, NotificationType type) {
        add(title, message, type, List.of());
    }

    public void add(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        notifications.put(new Key(title, message, type), new Notice(List.copyOf(actions), elapsed + DEFAULT_TIME));
    }

    static RecoverableAction buttons(List<RecoverableAction> actions) {
        RecoverableAction selected = null;
        int index = 0;
        for (var action : actions) {
            ImGui.pushID(index++);
            if (ImGui.button(action.caption())) selected = action;
            ImGui.popID();
        }
        return selected;
    }

    public void clearActions() {
        notifications.values().removeIf(notice -> !notice.actions.isEmpty());
    }

    public void update(float deltaTime) {
        elapsed += deltaTime;
        notifications.values().removeIf(notice -> notice.expires <= elapsed);
        if (notifications.isEmpty()) return;

        RecoverableAction selected = null;
        float bottom = Gdx.graphics.getHeight() - 15;
        var iterator = notifications.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var notification = entry.getKey();
            var actions = entry.getValue().actions;
            ImGui.setNextWindowPos(Gdx.graphics.getWidth() - 15, bottom, ImGuiCond.Always, 1, 1);
            ImGui.setNextWindowSize(300, 0);
            int flags = ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration
                | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoFocusOnAppearing;
            if (actions.isEmpty()) flags |= ImGuiWindowFlags.NoInputs;
            ImGui.begin("##notification" + notification.hashCode(), flags);
            ImGui.separatorText(notification.title);
            ImGui.pushStyleColor(
                ImGuiCol.Text,
                UiUtils.notificationTypeToColor(notification.type)
            );
            ImGui.textWrapped(notification.message);
            ImGui.popStyleColor();
            var clicked = buttons(actions);
            bottom -= ImGui.getWindowHeight() + 5;
            ImGui.end();
            if (clicked != null) {
                selected = clicked;
                iterator.remove();
            }
        }
        // Actions may enqueue another notification.
        if (selected != null) selected.runSafe();
    }
}
