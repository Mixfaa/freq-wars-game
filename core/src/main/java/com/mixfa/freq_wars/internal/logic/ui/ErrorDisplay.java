package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.time.Timer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;

public class ErrorDisplay {
    private String message;
    private List<RecoverableAction> actions = List.of();

    private Timer timer;
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream ps = new PrintStream(baos);

    public void displayError(Exception ex) {
        actions = List.of();
        if (ex instanceof RecoverableGameException recoverable) {
            actions = recoverable.getActions();
            ps.print(ex.getMessage());
        } else {
            ex.printStackTrace(ps);
        }
        message = baos.toString();
        message = message.isBlank() ? "Unknown error" : message;
        baos.reset();

        timer = new Timer(Duration.ofSeconds(4L));
    }

    public void close() {
        actions = List.of();
        message = null;
        timer = null;
    }

    public boolean isVisible() {
        return message != null;
    }

    public void update(float deltaTime) {
        if (message == null || timer == null) return;

        UiUtils.setNextWindowPosCenter();
        ImGui.begin("Error message", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        ImGui.textColored(0xFF0000FF, message);

        var selected = NotificationDisplay.buttons(actions);
        ImGui.end();
        if (selected != null) {
            close();
            try {
                selected.action().run();
            } catch (Exception e) {
                displayError(e);
            }
            return;
        }

        if (timer.update(deltaTime) >= 1)
            close();

        if (EscapeKeyInput.consumePress())
            close();
    }
}
