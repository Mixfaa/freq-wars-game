package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.carrotsearch.hppc.ObjectFloatHashMap;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.ImVec4;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

public class NotificationDisplay {
    public static final NotificationDisplay instance = new NotificationDisplay();

    @RequiredArgsConstructor
    public enum Type {
        GOOD(ImGui.colorConvertU32ToFloat4(0x39C44CFF)),
        BAD(ImGui.colorConvertU32ToFloat4(0xD73030FF)),
        INFO(ImGui.colorConvertU32ToFloat4(0xC0D730FF));

        public final ImVec4 textColor;
    }

    public ObjectFloatHashMap<Notification> notifications = new ObjectFloatHashMap<>();

    public static final float DEFAULT_TIME = 3.5f;

    public record Notification(String title, String message, Type type, float time) {
    }

    public void add(String title, String message, Type type) {
        add(new Notification(title, message, type, DEFAULT_TIME));
    }

    public void add(Notification notification) {
        notifications.put(notification, 0f);
    }

    private final List<Notification> deleteQueue = new ArrayList<>();

    public void update(float deltaTime) {
        if (notifications.isEmpty()) return;

        var notificationCounter = 1;
        var screenWidth = Gdx.graphics.getWidth();
        var screenHeight = Gdx.graphics.getHeight();

        var windowWidth = 300;
        var windowHeight = 100;
        for (var cursor : notifications) {
            var notification = cursor.key;
            cursor.value += deltaTime;
            notifications.put(notification, cursor.value);
            if (cursor.value >= notification.time) deleteQueue.add(notification);

            // render notification

            ImGui.setNextWindowPos(
                    screenWidth - (windowWidth + 15),
                    screenHeight - (((windowHeight + 5) * notificationCounter) + 15),
                    ImGuiCond.Appearing,
                    0.f, 0.f);

            ImGui.setNextWindowSize(windowWidth, windowHeight);
            ImGui.begin(notification.title, ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
            ImGui.separatorText(notification.title);
            ImGui.textWrapped(notification.message);
            ImGui.end();

            ++notificationCounter;
        }

        if (!deleteQueue.isEmpty()) {
            notifications.removeAll(deleteQueue::contains);
            deleteQueue.clear();
        }
    }
}