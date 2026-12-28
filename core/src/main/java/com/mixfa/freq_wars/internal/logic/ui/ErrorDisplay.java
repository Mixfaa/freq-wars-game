package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.mixfa.freq_wars.api.time.Timer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class ErrorDisplay {
    private String message;
    private String stackTrace;
    private List<RecoverableAction> actions = List.of();
    private boolean expandedDetails;

    private Timer timer;
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

    public void displayError(Exception ex) {
        actions = List.of();
        stackTrace = null;
        expandedDetails = false;
        if (ex instanceof RecoverableGameException recoverable) {
            actions = recoverable.getActions();
            message = cleanMessage(ex);
        } else if (ex instanceof GameException) {
            message = cleanMessage(ex);
        } else {
            message = cleanMessage(ex);
            ex.printStackTrace(ps);
            stackTrace = baos.toString(StandardCharsets.UTF_8);
            baos.reset();
        }
        timer = new Timer(Duration.ofSeconds(stackTrace == null ? 4L : 8L));
    }

    private static String cleanMessage(Exception ex) {
        String msg = ex.getMessage();
        return (msg == null || msg.isBlank()) ? ex.getClass().getSimpleName() : msg;
    }

    public void close() {
        actions = List.of();
        message = null;
        stackTrace = null;
        expandedDetails = false;
        timer = null;
    }

    public boolean isVisible() {
        return message != null;
    }

    public void update(float deltaTime) {
        if (message == null || timer == null) return;

        UiUtils.setNextWindowPosCenter();
        float maxWidth = Math.min(540f, Math.max(280f, Gdx.graphics.getWidth() - 40f));
        ImGui.setNextWindowSizeConstraints(260f, 0f, maxWidth, Math.min(420f, Gdx.graphics.getHeight() - 40f));
        ImGui.begin("Error###error-display", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoCollapse);

        ImGui.textColored(255, 130, 110, 255, message);

        if (stackTrace != null) {
            if (ImGui.treeNode("Technical details")) {
                expandedDetails = true;
                ImGui.beginChild("ErrorTrace", 0, 160, true);
                ImGui.textUnformatted(stackTrace);
                ImGui.endChild();
                if (ImGui.button("Copy details"))
                    Gdx.app.getClipboard().setContents(stackTrace);
                ImGui.treePop();
            } else {
                expandedDetails = false;
            }
        }

        var selected = NotificationDisplay.buttons(actions);
        if (ImGui.button("Dismiss [Esc]")) {
            ImGui.end();
            close();
            return;
        }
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

        if (!expandedDetails && timer.update(deltaTime) >= 1)
            close();

        if (EscapeKeyInput.consumePress())
            close();
    }
}
