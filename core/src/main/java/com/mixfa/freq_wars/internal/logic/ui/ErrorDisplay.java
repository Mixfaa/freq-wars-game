package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.Timer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;

public class ErrorDisplay {
    private String message;

    private Timer timer;
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream ps = new PrintStream(baos);

    public void displayError(
            Exception ex
    ) {
        ex.printStackTrace(ps);
        message = baos.toString();
        message = message.isBlank() ? "Unknown error" : message;
        baos.reset();

        timer = new Timer(
                Duration.ofSeconds(3L * StringUtils.countMatches(message, '\n') + 1)
        );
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

        ImGui.end();

        if (timer.update(deltaTime) >= 1)
            close();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            close();
    }
}