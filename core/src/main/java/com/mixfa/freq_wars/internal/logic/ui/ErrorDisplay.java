package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.mixfa.freq_wars.api.time.Timer;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.function.BiConsumer;

public class ErrorDisplay {
    private BiConsumer<Integer, Integer> focusHandler;
    private String structureLabel;
    private boolean hasLocation;
    private int locateX;
    private int locateY;

    private String message;
    private String stackTrace;
    private List<RecoverableAction> actions = List.of();
    private boolean expandedDetails;

    private Timer timer;
    private final ImBoolean windowOpen = new ImBoolean(true);
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

    public void setFocusHandler(BiConsumer<Integer, Integer> focusHandler) {
        this.focusHandler = focusHandler;
    }

    public void displayError(Exception ex) {
        displayError(ex, null, false, 0, 0);
    }

    public void displayError(Exception ex, Entity entity) {
        if (entity == null) {
            displayError(ex);
            return;
        }
        var pos = PositionComponent.mapper.get(entity);
        String label = StructureIcons.textName(entity);
        if (pos != null) displayError(ex, label, true, pos.tilePosX(), pos.tilePosY());
        else displayError(ex, label, false, 0, 0);
    }

    public void displayError(Exception ex, String structureLabel, int tx, int ty) {
        displayError(ex, structureLabel, true, tx, ty);
    }

    private void displayError(Exception ex, String structureLabel, boolean hasLocation, int tx, int ty) {
        this.structureLabel = structureLabel;
        this.hasLocation = hasLocation;
        this.locateX = tx;
        this.locateY = ty;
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
        structureLabel = null;
        hasLocation = false;
        locateX = 0;
        locateY = 0;
        actions = List.of();
        message = null;
        stackTrace = null;
        expandedDetails = false;
        timer = null;
    }

    public boolean isVisible() {
        return message != null;
    }

    String structureLabel() {
        return structureLabel;
    }

    String message() {
        return message;
    }

    RecoverableAction locateAction() {
        if (!hasLocation || focusHandler == null) return null;
        int tx = locateX, ty = locateY;
        return new RecoverableAction("Locate (" + tx + ", " + ty + ")", () -> {
            var handler = focusHandler;
            if (handler != null) handler.accept(tx, ty);
        });
    }

    public void update(float deltaTime) {
        if (message == null || timer == null) return;

        UiUtils.setNextWindowPosCenter();
        float maxWidth = Math.min(540f, Math.max(280f, Gdx.graphics.getWidth() - 40f));
        ImGui.setNextWindowSizeConstraints(260f, 0f, maxWidth, Math.min(420f, Gdx.graphics.getHeight() - 40f));
        windowOpen.set(true);
        ImGui.begin("Error###error-display", windowOpen, ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoCollapse);

        if (structureLabel != null && !structureLabel.isBlank())
            ImGui.textColored(255, 192, 90, 255, structureLabel);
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
        var locate = locateAction();
        boolean located = false;
        if (locate != null && ImGui.button(locate.caption()))
            located = true;
        if (locate != null) ImGui.sameLine();
        if (ImGui.button("Dismiss [Esc]") || !windowOpen.get()) {
            ImGui.end();
            close();
            return;
        }
        ImGui.end();

        if (located) {
            close();
            locate.runSafe();
            return;
        }

        if (selected != null) {
            String prevLabel = structureLabel;
            boolean prevHasLocation = hasLocation;
            int prevX = locateX;
            int prevY = locateY;
            close();
            try {
                selected.action().run();
            } catch (Exception e) {
                displayError(e, prevLabel, prevHasLocation, prevX, prevY);
            }
            return;
        }

        if (!expandedDetails && timer.update(deltaTime) >= 1)
            close();

        if (EscapeKeyInput.consumePress())
            close();
    }
}
