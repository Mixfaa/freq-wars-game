package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.internal.logic.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.type.ImString;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;

public class UIRenderingSystem extends EntitySystem {
    private final ImGuiImplGlfw imGuiGlfw;
    private final ImGuiImplGl3 imGuiGl3;
    private final OrthographicCamera camera;
    private final CloudStorageSystem cloudStorageSystem;
    private final CodeExecutionSystem codeExecutionSystem;
    private final StructureSystem structureSystem;
    private final MiningSystem miningSystem;
    private final ResourceProcessingSystem resourceProcessingSystem;

    private float selectionX = 0;
    private float selectionY = 0;

    private final ContextMenu contextMenu = new ContextMenu();
    private final ErrorDisplay errorDisplay = new ErrorDisplay();

    private class ContextMenu {
        private boolean opened = false;
        private int contextMenuOption = 0;
        private RenderableMenu renderableMenu = null;

        public boolean isOpened() {
            return opened || renderableMenu != null;
        }

        private record ContextMenuOption(
                String caption,
                ContextMenuAction contextMenuAction
        ) {
        }

        @FunctionalInterface
        private interface ContextMenuAction {
            void accept(int x, int y);
        }

        @FunctionalInterface
        private interface RenderableMenu {
            boolean render();
        }

        private final List<ContextMenuOption> contextMenuOptions = List.of(
                new ContextMenuOption("Delete", this::delete),
                new ContextMenuOption("Copy coords", this::copyCoords),
                new ContextMenuOption("Add miner", (x, y) -> this.renderableMenu = new StrucutreCreateMenu(x, y, StrucutreCreateMenu.Type.MINER)),
                new ContextMenuOption("Add processor", (x, y) -> this.renderableMenu = new StrucutreCreateMenu(x, y, StrucutreCreateMenu.Type.PROCESSOR)),
                new ContextMenuOption("Upgrade", this::upgrade)
        );

        public void delete(int x, int y) {
            GameCtx.instance().removeStructure(x, y);
        }

        public void copyCoords(int x, int y) {
            GLFW.glfwSetClipboardString(0, "%d, %d".formatted(x, y));
        }

        public void upgrade(int x, int y) {
            var ent = structureSystem.findEntity(x, y);
            if (ent == null) throw new GameException("Structure not found");

            var minerComp = MinerComponent.mapper.get(ent);
            if (minerComp != null) {
                var nextLevel = minerComp.level.nextLevel();
                if (nextLevel == null) return;
                miningSystem.upgradeMiner(ent, nextLevel);
            }

            var processorComp = ResourceProcessorComponent.mapper.get(ent);
            if (processorComp != null) {
                var nextLevel = processorComp.level().nextLevel();
                if (nextLevel == null) return;
                resourceProcessingSystem.upgradeProcessor(ent, nextLevel);
            }
        }

        @RequiredArgsConstructor
        private class StrucutreCreateMenu implements RenderableMenu {
            private final int x;
            private final int y;
            private final Type type;
            private boolean focus = true;
            private final ImString text = new ImString();

            enum Type {
                MINER,
                PROCESSOR
            }

            @Override
            public boolean render() {
                boolean close = false;
                ImGui.begin("Structure creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
                if (focus) {
                    ImGui.setKeyboardFocusHere();
                    focus = false;
                }
                ImGui.inputText("Creation function", text);
                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    close = true;
                    try {
                        switch (type) {
                            case MINER -> {
                                var creator = (StructureCreators.Miner<?>) codeExecutionSystem.getObjectFromCode(
                                        "StructureCreators.Miner<?>",
                                        text.get());
                                GameCtx.instance().deployMiner(x, y, creator);
                            }
                            case PROCESSOR -> {
                                var creator = (StructureCreators.Processor<?>) codeExecutionSystem.getObjectFromCode(
                                        "StructureCreators.Processor<?>",
                                        text.get());
                                GameCtx.instance().deployProcessor(x, y, creator);
                            }
                        }

                    } catch (Exception e) {
                        errorDisplay.displayError(e);
                        e.printStackTrace();
                    }
                }
                ImGui.end();

                return close || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
            }
        }

        public void update(float selectionWindowX, float selectionWindowY) {
            ContextMenuAction actionToCall = null;
            if (Gdx.input.isKeyJustPressed(Input.Keys.X))
                opened = !opened;

            if (renderableMenu != null) {
                ImGui.setNextWindowPos(selectionWindowX + 5f, selectionWindowY);
                var shouldClose = renderableMenu.render();
                if (shouldClose)
                    renderableMenu = null;
                return;
            }

            if (!opened)
                return;

            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                if (--contextMenuOption < 0) contextMenuOption = contextMenuOptions.size() - 1;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
                if (++contextMenuOption >= contextMenuOptions.size()) contextMenuOption = 0;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
                opened = false;

            ImGui.setNextWindowPos(selectionWindowX + 5f, selectionWindowY);
            ImGui.begin("###contextMenu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

            for (int i = 0; i < contextMenuOptions.size(); i++) {
                var option = contextMenuOptions.get(i);
                ImGui.selectable(option.caption, contextMenuOption == i);
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                var option = contextMenuOptions.get(contextMenuOption);
                actionToCall = option.contextMenuAction;
                contextMenuOption = 0;
                opened = false;
            }

            ImGui.end();

            if (actionToCall != null)
                actionToCall.accept((int) selectionX, (int) selectionY);
        }
    }

    private static class ErrorDisplay {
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

            ImGui.setNextWindowPos(
                    Gdx.graphics.getWidth() / 2f,
                    Gdx.graphics.getHeight() / 2f,
                    imgui.flag.ImGuiCond.Appearing,
                    0.5f,
                    0.5f
            );
            ImGui.begin("Error message", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

            ImGui.textColored(0xFF0000FF, message);

            ImGui.end();

            if (timer.update(deltaTime) >= 1)
                close();

            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
                close();
        }
    }

    public UIRenderingSystem(ImGuiImplGlfw imGuiGlfw, ImGuiImplGl3 imGuiGl3, OrthographicCamera camera, CloudStorageSystem cloudStorageSystem, StructureSystem structureSystem, CodeExecutionSystem codeExecutionSystem, MiningSystem miningSystem, ResourceProcessingSystem resourceProcessingSystem) {
        super(1000);
        this.imGuiGlfw = imGuiGlfw;
        this.imGuiGl3 = imGuiGl3;
        this.camera = camera;
        this.cloudStorageSystem = cloudStorageSystem;
        this.codeExecutionSystem = codeExecutionSystem;
        this.structureSystem = structureSystem;
        this.miningSystem = miningSystem;
        this.resourceProcessingSystem = resourceProcessingSystem;
    }

    @Override
    public void update(float deltaTime) {
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();

        if (!contextMenu.isOpened()) {
            if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
                var x = Gdx.input.getX();
                var y = Gdx.input.getY();

                var coords = camera.unproject(new Vector3(x, y, 0));
                float mouseTileX = (int) (coords.x / GameConstants.TILE_WIDTH);
                float mouseTileY = (int) (coords.y / GameConstants.TILE_HEIGHT);
                selectionX = mouseTileX;
                selectionY = mouseTileY;
            }

            // Move selection with arrow keys
            var movingDelta = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) ? 10 : 1;
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.LEFT))
                selectionX -= movingDelta;
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.RIGHT))
                selectionX += movingDelta;
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.UP))
                selectionY += movingDelta;
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.DOWN))
                selectionY -= movingDelta;

            if (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) && Gdx.input.isKeyPressed(Input.Keys.C))
                GLFW.glfwSetClipboardString(0L, "%.0f, %.0f".formatted(selectionX, selectionY));
        }
        // Adjust camera to keep selection square in viewport bounds
        float viewWidthHalf = (camera.viewportWidth * camera.zoom) / 2f;
        float viewHeightHalf = (camera.viewportHeight * camera.zoom) / 2f;

        float tileX = selectionX * GameConstants.TILE_WIDTH;
        float tileY = selectionY * GameConstants.TILE_HEIGHT;

        float oldX = camera.position.x;
        float oldY = camera.position.y;

        camera.position.x = Math.clamp(camera.position.x, tileX + GameConstants.TILE_WIDTH * 2f - viewWidthHalf, tileX - GameConstants.TILE_WIDTH + viewWidthHalf);
        camera.position.y = Math.clamp(camera.position.y, tileY + GameConstants.TILE_HEIGHT * 2f - viewHeightHalf, tileY - GameConstants.TILE_HEIGHT + viewHeightHalf);

        if (camera.position.x != oldX || camera.position.y != oldY)
            camera.update();

        var worldMin = new Vector3(selectionX * GameConstants.TILE_WIDTH, selectionY * GameConstants.TILE_HEIGHT, 0);
        var worldMax = new Vector3((selectionX + 1) * GameConstants.TILE_WIDTH, ((selectionY + 1) * GameConstants.TILE_HEIGHT), 0);

        camera.project(worldMin);
        camera.project(worldMax);

        float screenHeight = Gdx.graphics.getHeight();
        float minX = worldMin.x;
        float minY = screenHeight - worldMax.y;
        float maxX = worldMax.x;
        float maxY = screenHeight - worldMin.y;

        int col = 0xFF00A5FF;
        ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, col, 0.0f, 0, 3.0f);

        try {
            contextMenu.update(maxX, maxY);
        } catch (GameException e) {
            errorDisplay.displayError(e);
        }

        errorDisplay.update(deltaTime);

        ImGui.begin("###poswindow", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        ImGui.textUnformatted(
                String.format("Position: %.0f : %.0f", selectionX, selectionY)
        );

        if (ImGui.isMouseClicked(0)) {
            GLFW.glfwSetClipboardString(0L, "%.0f, %.0f".formatted(selectionX, selectionY));
        }

        var ores = cloudStorageSystem.getStorage();
        ImGui.textUnformatted(
                String.format(
                        "Ores:\nAlpha: %d\nBeta: %d\nGamma: %d\nCloud: %d", ores.getOrDefault(ResourceType.ORE_ALPHA, 0L), ores.getOrDefault(ResourceType.ORE_BETA, 0L), ores.getOrDefault(ResourceType.ORE_GAMMA, 0L), ores.getOrDefault(ResourceType.CLOUD_TOKEN, 0L)
                )
        );
        ImGui.end();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }
}
