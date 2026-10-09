package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.mixfa.freq_wars.api.time.Timer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ErrorDisplay {
    private String message;
    private List<RecoverableAction> actions = new ArrayList<>();

    private Timer timer;
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream ps = new PrintStream(baos);

    public static final ErrorDisplay instance = new ErrorDisplay();

    public void displayError(
            Exception ex
    ) {
        ex.printStackTrace(ps);
        message = baos.toString();
        message = message.isBlank() ? "Unknown error" : message;
        baos.reset();
        if (ex instanceof RecoverableGameException rge)
            actions = rge.getActions();

        timer = new Timer(Duration.ofSeconds(4L));
    }

    public void close() {
        message = null;
        timer = null;
    }

    public void update(float deltaTime) {
        if (message == null || timer == null) return;

        Utils.setNextWindowPosCenter();
        ImGui.begin("Error message", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        ImGui.textColored(0xFF0000FF, message);

        for (var action : actions) {
            if (ImGui.button(action.caption()))
                action.runSafe();
            ImGui.sameLine();
        }

        ImGui.end();

        if (timer.update(deltaTime) >= 1)
            close();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            close();
    }
}