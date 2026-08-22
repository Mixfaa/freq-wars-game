package com.mixfa.freq_wars.internal.logic.ui;


import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.group.GroupSystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.task.component.TaskComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.*;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.extension.texteditor.TextEditor;
import imgui.extension.texteditor.TextEditorLanguage;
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
                int defaultID,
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
                new ContextMenuOption(2, "Copy coordinates", this::copyCoords),
                new ContextMenuOption(3, "Add miner", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.MINER)),
                new ContextMenuOption(4, "Add processor", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.PROCESSOR)),
                new ContextMenuOption(5, "Add structure", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.STRUCTURE)),
                new ContextMenuOption(6, "Add transmitter", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.TRANSMITTER)),
                new ContextMenuOption(7, "Add jammer", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.JAMMER)),
                new ContextMenuOption(8, "Add healer", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.HEALER)),
                new ContextMenuOption(9, "Upgrade", (x, y) -> this.renderableMenu = new UpgradeStructureMenu(x, y)),
                new ContextMenuOption(10, "NSData manager", (x, y) -> this.renderableMenu = new NSDataManager(x, y, sc)),
                new ContextMenuOption(11, "Packet handler menu", (x, y) -> this.renderableMenu = new PacketHandlerMenu(x, y, sc)),
                new ContextMenuOption(12, "Network edit menu", (_, _) -> this.renderableMenu = new NetworkEditMenu(sc)),
                new ContextMenuOption(13, "Set processor conversion", (x, y) -> this.renderableMenu = new SetProcessorConversionMenu(x, y, sc)),
                new ContextMenuOption(14, "save", (x, y) -> {
                    sc.serializationSystem().save();
                }),
                new ContextMenuOption(14, "restore", (x, y) -> {
                    GameCtx.instance().addTask(() -> {
                        sc.serializationSystem().restore();
                        sc.serializationSystem().restore2();
                    });
                    sc.serializationSystem().restore();
                }),
                new ContextMenuOption(15, "Install module", (x, y) -> this.renderableMenu = new InstallProcessorModule(x, y, sc)),
                new ContextMenuOption(16, "Create task", (x, y) -> GameCtx.instance().createTask(x, y)),
                new ContextMenuOption(17, "Add radar", (x, y) -> this.renderableMenu = new StructureCreateMenu(sc, x, y, StructureImplOptions.Type.RADAR)),
                new ContextMenuOption(18, "Add big miner", (x, y) -> this.renderableMenu = new BigMinerDeployMenu(sc, x, y))
        ));
        private final ImString optionText = new ImString();

        private final Comparator<ContextMenuOption> comparator = (o1, o2) -> {
            var c1 = StringUtils.countMatches(o1.caption.toLowerCase(), optionText.get());
            var c2 = StringUtils.countMatches(o2.caption.toLowerCase(), optionText.get());

            return Integer.compare(c2, c1);
        };

        private final Comparator<ContextMenuOption> defaultComparator = Comparator.comparingInt(o -> o.defaultID);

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
                contextMenuOptions.sort(defaultComparator);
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
                contextMenuOptions.sort(defaultComparator);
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
                contextMenuOptions.sort(defaultComparator);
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
            CodeExecutionSystem codeExecutionSystem,
            StructureSystem structureSystem,
            MapSystem mapSystem,
            GroupSystem groupSystem,
            SerializationSystem serializationSystem,
            ResourceProcessingSystem resourceProcessingSystem,
            StructureUpdateSystem structureUpdateSystem,
            NetworkModel networkModel
    ) {
        super(1000);
        this.imGuiGlfw = imGuiGlfw;
        this.imGuiGl3 = imGuiGl3;
        this.camera = camera;
        this.sc = new SystemsContainer(
                codeExecutionSystem,
                structureSystem,
                mapSystem,
                groupSystem,
                networkModel,
                serializationSystem,
                resourceProcessingSystem,
                structureUpdateSystem,
                camera,
                errorDisplay
        );
    }

    public boolean isControlProcessingPaused() {
        return contextMenu.isOpened();
    }


    private final Vector3 tempCoordinatesVector = new Vector3();
    private final Vector3 tempWorldMinVector = new Vector3();
    private final Vector3 tempWorldMaxVector = new Vector3();
    private final ObjectLongHashMap<ResourceType> minerDepositTable = new ObjectLongHashMap<>();

    @Override
    public void update(float deltaTime) {
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();

        if (!contextMenu.isOpened()) {
            if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
                var x = Gdx.input.getX();
                var y = Gdx.input.getY();

                tempCoordinatesVector.set(x, y, 0);
                var coordinates = camera.unproject(tempCoordinatesVector);
                float mouseTileX = (int) (coordinates.x / GameConstants.TILE_WIDTH);
                float mouseTileY = (int) (coordinates.y / GameConstants.TILE_HEIGHT);
                selectionX = mouseTileX;
                selectionY = mouseTileY;
            }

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

        tempWorldMinVector.set(selectionX * GameConstants.TILE_WIDTH, selectionY * GameConstants.TILE_HEIGHT, 0);
        tempWorldMaxVector.set((selectionX + 1) * GameConstants.TILE_WIDTH, ((selectionY + 1) * GameConstants.TILE_HEIGHT), 0);

        camera.project(tempWorldMinVector);
        camera.project(tempWorldMaxVector);

        float screenHeight = Gdx.graphics.getHeight();
        float minX = tempWorldMinVector.x;
        float minY = screenHeight - tempWorldMaxVector.y;
        float maxX = tempWorldMaxVector.x;
        float maxY = screenHeight - tempWorldMinVector.y;

        int col = 0xFF00A5FF;
        ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, col, 0.0f, 0, 3.0f);

        try {
            contextMenu.update(maxX, maxY);
        } catch (GameException e) {
            errorDisplay.displayError(e);
        }

        errorDisplay.update(deltaTime);
        ImGui.begin("###poswindow", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        TextEditor te = new TextEditor();
        te.setLanguage(TextEditorLanguage.Cpp());

        var selectX = (int) selectionX;
        var selectY = (int) selectionY;
        ImGui.separatorText("Posititon");
        ImGui.textUnformatted(
                Utils.makePositionString(selectX, selectY)
        );
        ImGui.separatorText("Cloud storage resources");
        ImGui.text("Total backpressure: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(sc.networkModel().totalBackpressure()));

        if (Utils.isInWorldBounds(selectX, selectY)) {
            var tile = sc.mapSystem().getWorldMap()[selectX][selectY];

            ImGui.separatorText("Selected tile data");

            switch (tile) {
                case WorldMapTile.EmptyTile _ -> ImGui.text("Empty tile");
                case WorldMapTile.EnemySpawner _ -> ImGui.text("Enemy spawner");
                case WorldMapTile.Obstacle _ -> ImGui.text("Obstacle");
                case WorldMapTile.OreDeposit oreDeposit -> {
                    ImGui.text("Ore deposit");
                    ImGui.text(oreDeposit.oreType.name());
                    ImGui.text("Multiplier:");
                    ImGui.sameLine();
                    ImGui.text(Float.toString(oreDeposit.amountSpeedMultiplier));
                }
            }

            if (tile instanceof WorldMapTile.EntityContainer entityContainer) {
                if (entityContainer.entity() != null) {
                    ImGui.separatorText("Placed entities:");
                    var entity = entityContainer.entity();
                    var nameCmp = NameComponent.mapper.get(entity);
                    if (nameCmp != null) {
                        ImGui.text("Name:");
                        ImGui.sameLine();
                        ImGui.text(nameCmp.name);
                    }

                    ImGui.text("Backpressure: ");
                    ImGui.sameLine();
                    ImGui.text(String.valueOf(sc.networkModel().backpressure(entity)));

                    var structCmp = StructureComponent.mapper.get(entity);
                    if (structCmp != null) {
                        ImGui.text("Structure type:");
                        ImGui.sameLine();
                        ImGui.text(structCmp.type.name());
                        ImGui.text("Healthy: ");
                        ImGui.sameLine();
                        ImGui.text(String.valueOf(structCmp.structControl.isHealthy()));

                        ImGui.text("Structure inventory:");
                        Utils.renderImGuiResourceTable("Structure resources", structCmp.resources.entrySet());
                    }

                    var minerCmp = MinerComponent.mapper.get(entity);
                    if (minerCmp != null) {
                        ImGui.separatorText("Miner:");

                        minerDepositTable.clear();

                        for (MinerComponent.DepositData deposit : minerCmp.deposits) {
                            minerDepositTable.addTo(deposit.type(), (long) (minerCmp.level.extractionRate * deposit.amountSpeedMultipler()));
                        }

                        Utils.renderImGuiResourceTableAndPerSecond(
                                "Ore Producing",
                                minerDepositTable,
                                minerCmp.timer.tickDuration(), 0);
                    }

                    var resourceProcessorCmp = ResourceProcessorComponent.mapper.get(entity);
                    if (resourceProcessorCmp != null) {
                        ImGui.separatorText("Resource processor:");
                        ImGui.text("Conversion: ");
                        ImGui.sameLine();
                        var conversion = resourceProcessorCmp.resourceConvertion();
                        ImGui.text(conversion == null ? "null" : conversion.name());

                        ImGui.text("Module: ");
                        ImGui.sameLine();
                        ImGui.text(resourceProcessorCmp.processingModule.name());

                        ImGui.text("Is active: ");
                        ImGui.sameLine();
                        ImGui.text(String.valueOf(resourceProcessorCmp.timer.isActive()));

                        Utils.renderImGuiResourceTableAndPerSecond("Consuming", resourceProcessorCmp.conversionInputs.entrySet(), resourceProcessorCmp.timer.tickDuration());
                        Utils.renderImGuiResourceTableAndPerSecond("Producing", resourceProcessorCmp.conversionOutputs.entrySet(), resourceProcessorCmp.timer.tickDuration());
                    }

                    var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(entity);
                    if (resourceConsumerCmp != null) {
                        ImGui.separatorText("Resource consumer:");
                        ImGui.text("Working: ");
                        ImGui.sameLine();
                        ImGui.text(String.valueOf(resourceConsumerCmp.isWorking));
                        Utils.renderImGuiResourceTableAndPerSecond("Consuming resources", resourceConsumerCmp.resources.entrySet(), resourceConsumerCmp.clock.tickDuration());
                    }

                    var healthCmp = HealthComponent.mapper.get(entity);
                    if (healthCmp != null) {
                        ImGui.separatorText("Health:");
                        ImGui.text(String.valueOf(healthCmp.health));
                    }

                    var taskCmp = TaskComponent.mapper.get(entity);
                    if (taskCmp != null) {
                        ImGui.separatorText("Task:");
                        Utils.renderImGuiResourceTable("Task target", taskCmp.task.entrySet());
                        Utils.renderImGuiResourceTable("Task progress", taskCmp.progress.entrySet());
                    }
                }
            }
        }

        if (ImGui.isMouseClicked(0)) {
            GLFW.glfwSetClipboardString(0L, "%.0f, %.0f".formatted(selectionX, selectionY));
        }

        ImGui.end();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }
}