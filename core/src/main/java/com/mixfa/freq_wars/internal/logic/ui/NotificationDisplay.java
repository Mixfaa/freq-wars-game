package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationDisplay {
    public static final NotificationDisplay instance = new NotificationDisplay();
    public static final float DEFAULT_TIME = 3.5f;

    private static class MutableFloat {
        public float value = 0.f;
    }

    private final Map<Notification, MutableFloat> notifications = new HashMap<>();

    public record Notification(String title, String message, NotificationType type, float time,
                               List<RecoverableAction> actions) {
    }


    public void add(String title, String message, NotificationType type) {
        add(new Notification(title, message, type, DEFAULT_TIME, List.of()));
    }

    public void add(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        add(new Notification(title, message, type, DEFAULT_TIME, actions));
    }

    public void add(Notification notification) {
        notifications.put(notification, new MutableFloat());
    }

    private final List<Notification> deleteQueue = new ArrayList<>();

    public void update(float deltaTime) {
        if (notifications.isEmpty()) return;

        var notificationCounter = 1;
        var screenWidth = Gdx.graphics.getWidth();
        var screenHeight = Gdx.graphics.getHeight();

        var windowWidth = 300;
        var windowHeight = 100;

        for (var entry : notifications.entrySet()) {
            var notification = entry.getKey();
            var timer = entry.getValue();
            timer.value += deltaTime;
            if (timer.value >= notification.time) deleteQueue.add(notification);

            // render notification
            ImGui.setNextWindowPos(
                    screenWidth - (windowWidth + 15),
                    screenHeight - (((windowHeight + 5) * notificationCounter) + 15),
                    ImGuiCond.Appearing,
                    0.f, 0.f);

            ImGui.setNextWindowSize(windowWidth, windowHeight);
            var flags = ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.NoMove;
            ImGui.begin(notification.title, flags);
            ImGui.separatorText(notification.title);
            ImGui.pushStyleColor(
                    ImGuiCol.Text,
                    Utils.notificationTypeToColor(notification.type)
            );
            ImGui.textWrapped(notification.message);
            ImGui.popStyleColor();
            for (var action : notification.actions) {
                if (ImGui.button(action.caption()))
                    action.runSafe();
                ImGui.sameLine();
            }
            ImGui.end();

            ++notificationCounter;
        }

        if (!deleteQueue.isEmpty()) {
            deleteQueue.forEach(notifications::remove);
            deleteQueue.clear();
        }
    }
}