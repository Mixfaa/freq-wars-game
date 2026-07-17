package com.mixfa.freq_wars.internal.logic.ui;


import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.group.GroupSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.InstantTransferMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.NetworkEditMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.RenderableMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.StructreCreateMenu;
import com.mixfa.freq_wars.internal.logic.wire.OpticFiberSystem;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.type.ImString;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class UIRenderingSystem extends EntitySystem {
    private final ImGuiImplGlfw imGuiGlfw;
    private final ImGuiImplGl3 imGuiGl3;
    private final OrthographicCamera camera;
    private final CloudStorageSystem cloudStorageSystem;
    private final SystemsContainer sc;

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
                int defaultid,
                String caption,
                ContextMenuAction contextMenuAction
        ) {
        }

        @FunctionalInterface
        private interface ContextMenuAction {
            void accept(int x, int y);
        }

        private final List<ContextMenuOption> contextMenuOptions = new ArrayList<>(List.of(
                new ContextMenuOption(1, "Delete", this::delete),
                new ContextMenuOption(2, "Copy coords", this::copyCoords),
                new ContextMenuOption(3, "Add miner", (x, y) -> this.renderableMenu = new StructreCreateMenu(sc, x, y, StructreCreateMenu.Type.MINER)),
                new ContextMenuOption(4, "Add processor", (x, y) -> this.renderableMenu = new StructreCreateMenu(sc, x, y, StructreCreateMenu.Type.PROCESSOR)),
                new ContextMenuOption(5, "Add structure", (x, y) -> this.renderableMenu = new StructreCreateMenu(sc, x, y, StructreCreateMenu.Type.STRUCTURE)),
                new ContextMenuOption(6, "Add transmitter", (x, y) -> this.renderableMenu = new StructreCreateMenu(sc, x, y, StructreCreateMenu.Type.TRANSMITTER)),
                new ContextMenuOption(7, "Add router", (x, y) -> this.renderableMenu = new StructreCreateMenu(sc, x, y, StructreCreateMenu.Type.ROUTER)),
                new ContextMenuOption(8, "Upgrade", (x, y) -> GameCtx.instance().upgradeStructure(x, y)),
                new ContextMenuOption(10, "Add instant  transfer", (x, y) -> this.renderableMenu = new InstantTransferMenu(sc, x, y)),
                new ContextMenuOption(11, "Open network edit menu", (_, _) -> this.renderableMenu = new NetworkEditMenu(sc))
        ));
        private final ImString optionText = new ImString();

        private final Comparator<ContextMenuOption> comparator = (o1, o2) -> {
            var c1 = StringUtils.countMatches(o1.caption.toLowerCase(), optionText.get());
            var c2 = StringUtils.countMatches(o2.caption.toLowerCase(), optionText.get());

            return Integer.compare(c2, c1);
        };

        private final Comparator<ContextMenuOption> defaultComarator = Comparator.comparingInt(o -> o.defaultid);

        public void delete(int x, int y) {
            GameCtx.instance().removeStructure(x, y);
        }

        public void copyCoords(int x, int y) {
            GLFW.glfwSetClipboardString(0, "%d, %d".formatted(x, y));
        }

        public void update(float selectionWindowX, float selectionWindowY) {
            ContextMenuAction actionToCall = null;
            if (Gdx.input.isKeyJustPressed(Input.Keys.X)) {
                opened = !opened;
                contextMenuOptions.sort(defaultComarator);
                optionText.clear();
            }

            if (renderableMenu != null) {
                try {
                    var shouldClose = renderableMenu.render();
                    if (shouldClose)
                        renderableMenu = null;
                } catch (GameException e) {
                    renderableMenu = null;
                    throw e;
                }
                return;
            }

            if (!opened)
                return;

            contextMenuOption = Utils.handleContextMenuKeys(
                    contextMenuOption,
                    contextMenuOptions.size()
            );

            if (contextMenuOption == -1) {
                contextMenuOption = 0;
                opened = false;
                contextMenuOptions.sort(defaultComarator);
                optionText.clear();
                return;
            }

            ImGui.setNextWindowPos(selectionWindowX + 5f, selectionWindowY);
            ImGui.begin("###contextMenu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

            ImGui.setKeyboardFocusHere();
            if (ImGui.inputText("Search", optionText)) {
                contextMenuOptions.sort(comparator);
            }
            for (int i = 0; i < contextMenuOptions.size(); i++) {
                var option = contextMenuOptions.get(i);
                ImGui.selectable(option.caption, contextMenuOption == i);
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                var option = contextMenuOptions.get(contextMenuOption);
                actionToCall = option.contextMenuAction;
                contextMenuOption = 0;
                contextMenuOptions.sort(defaultComarator);
                optionText.clear();
                opened = false;
            }

            ImGui.end();

            if (actionToCall != null)
                actionToCall.accept((int) selectionX, (int) selectionY);
        }
    }


    public UIRenderingSystem(
            ImGuiImplGlfw imGuiGlfw,
            ImGuiImplGl3 imGuiGl3,
            OrthographicCamera camera,
            CloudStorageSystem cloudStorageSystem,
            CodeExecutionSystem codeExecutionSystem,
            InventorySystem inventorySystem,
            MapSystem mapSystem,
            GroupSystem groupSystem,
            OpticFiberSystem opticFiberSystem
    ) {
        super(1000);
        this.imGuiGlfw = imGuiGlfw;
        this.imGuiGl3 = imGuiGl3;
        this.camera = camera;
        this.cloudStorageSystem = cloudStorageSystem;
        this.sc = new SystemsContainer(
                codeExecutionSystem,
                inventorySystem,
                mapSystem,
                groupSystem,
                opticFiberSystem,
                errorDisplay
        );
    }

    public boolean isControlProcessingPaused() {
        return contextMenu.isOpened();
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
                Utils.makePositionString((int) selectionX, (int) selectionY)
        );
        cloudStorageSystem.getStorage().forEach((type, amount) -> ImGui.text(Utils.makeResourseString(type, amount)));

        if (ImGui.isMouseClicked(0)) {
            GLFW.glfwSetClipboardString(0L, "%.0f, %.0f".formatted(selectionX, selectionY));
        }

        ImGui.end();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }
}
