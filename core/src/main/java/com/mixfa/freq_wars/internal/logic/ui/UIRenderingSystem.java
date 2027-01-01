package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.internal.PauseState;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.objectives.Objectives;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.rendering.LinkPath;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.InventoryMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.PowerMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.TechnologyMenu;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiWindowFlags;

public class UIRenderingSystem {
    private final OrthographicCamera camera;
    private final SystemsContainer sc;

    private int selectionX, selectionY;
    private final PauseState pause;
    private boolean ranges;
    private WorldMapTile[][] currentWorld;
    private final TacticalMap tacticalMap;
    private final TransferPopup transferPopup;
    private final CloudStorageSystem storage;
    private final ResearchSystem research;
    private final PowerSystem power;
    private final EnemySystem enemies;
    private final OpeningGuide guide;
    private final ProductionPanel production;
    private final ScriptEditor scriptEditor;
    private final AscensionWindow ascension;
    private final CommandPaletteMenu palette;
    private final BuildBar buildBar;
    private final SelectionInspector inspector;
    private final WireEditController wireEditor;

    private final Vector3 tempCoordinatesVector = new Vector3();
    private final Vector3 tempWorldMinVector = new Vector3();
    private final Vector3 tempWorldMaxVector = new Vector3();
    private final Vector3 tempWirePoint = new Vector3();
    private final LinkPath previewPath = new LinkPath();
    private final float[] previewScreenX = new float[LinkPath.MAX_POINTS];
    private final float[] previewScreenY = new float[LinkPath.MAX_POINTS];

    public UIRenderingSystem(PauseState pause, SystemsContainer sc) {
        this.pause = pause;
        this.camera = sc.camera();
        this.sc = sc;
        var engine = sc.mapSystem().getEngine();
        storage = engine.getSystem(CloudStorageSystem.class);
        power = engine.getSystem(PowerSystem.class);
        research = engine.getSystem(ResearchSystem.class);
        enemies = engine.getSystem(EnemySystem.class);
        var project = engine.getSystem(AscensionSystem.class);
        guide = new OpeningGuide(sc, Objectives.PROGRESSION);
        production = new ProductionPanel(sc);
        tacticalMap = new TacticalMap(sc);
        transferPopup = new TransferPopup(sc);
        scriptEditor = new ScriptEditor(sc);
        ascension = new AscensionWindow(sc, storage, research, project);
        palette = new CommandPaletteMenu(sc, pause, storage, research, production, ascension, this);
        buildBar = new BuildBar(sc, storage);
        inspector = new SelectionInspector(sc, storage, power, research, project, enemies, palette);
        wireEditor = new WireEditController(sc);
        sc.notificationDisplay().setFocusHandler(this::focus);
        sc.errorDisplay().setFocusHandler(this::focus);
        camera.zoom = .75f;
        focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2);
    }

    public int selectionTileX() {
        return selectionX;
    }

    public int selectionTileY() {
        return selectionY;
    }

    public boolean showRanges() {
        return ranges;
    }

    void toggleRanges() {
        ranges = !ranges;
    }

    public void dispose() {
        sc.notificationDisplay().setFocusHandler(null);
        sc.errorDisplay().setFocusHandler(null);
        scriptEditor.dispose();
        tacticalMap.dispose();
    }

    void focus(int x, int y) {
        selectionX = Math.clamp(x, 0, GameConstants.WORLD_WIDTH - 1);
        selectionY = Math.clamp(y, 0, GameConstants.WORLD_HEIGHT - 1);
        camera.position.set((selectionX + .5f) * GameConstants.TILE_WIDTH,
            (selectionY + .5f) * GameConstants.TILE_HEIGHT, 0);
        camera.update();
    }

    void chooseBuild(StructureDefinition item) {
        if (item.powerEquipment()) palette.showMenu(new PowerMenu(sc, selectionX, selectionY));
        else palette.construct(item, selectionX, selectionY);
    }

    static boolean matchesSearch(String caption, String keywords, String query) {
        return CommandPaletteMenu.matchesSearch(caption, keywords, query);
    }

    private void toggleLink(int x, int y) {
        var from = sc.mapSystem().findEntity(selectionX, selectionY);
        var to = sc.mapSystem().findEntity(x, y);
        if (from == null || to == null || from == to) {
            sc.notificationDisplay().add("Wiring", "Select two different structures", NotificationType.BAD);
            return;
        }
        var a = StructureComponent.mapper.get(from).structControl;
        var b = StructureComponent.mapper.get(to).structControl;
        boolean bidirectional = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
        try {
            if (bidirectional) {
                if (a.ports().canSendTo(b) && b.ports().canSendTo(a)) NetworkModel.disconnectNodes(a, b);
                else NetworkModel.connectNodes(a, b);
            } else {
                if (a.ports().canSendTo(b)) NetworkModel.disconnectOneWay(a, b);
                else NetworkModel.connectOneWay(a, b);
            }
        } catch (GameException e) {
            sc.notificationDisplay().addForEntity(from, "Wiring",
                StructureIcons.textName(from) + " -> " + StructureIcons.textName(to) + "\n" + e.getMessage(),
                NotificationType.BAD);
        }
    }

    public boolean cameraLocked() {
        return pause.menuOpen() || isControlProcessingPaused();
    }

    public boolean canOpenContextMenu() {
        return !pause.menuOpen()
            && !scriptEditor.isOpen()
            && !sc.uiServicesContainer().settingsWindowManager().hasOpenWindows()
            && !sc.errorDisplay().isVisible()
            && palette.activeMenu() == null
            && !wireEditor.isDragging();
    }

    public boolean openContextMenuAt(int screenX, int screenY) {
        if (!canOpenContextMenu()) return false;
        var coordinates = camera.unproject(tempCoordinatesVector.set(screenX, screenY, 0));
        int x = (int) Math.floor(coordinates.x / GameConstants.TILE_WIDTH);
        int y = (int) Math.floor(coordinates.y / GameConstants.TILE_HEIGHT);
        if (!Utils.isInWorldBounds(x, y)) return false;
        selectionX = x;
        selectionY = y;
        palette.open(selectionX, selectionY, false);
        return true;
    }

    public boolean isControlProcessingPaused() {
        return palette.isOpened()
            || scriptEditor.isOpen()
            || sc.uiServicesContainer().settingsWindowManager().hasOpenWindows()
            || sc.errorDisplay().isVisible()
            || wireEditor.isDragging();
    }

    public void render() {
        sc.uiServicesContainer().settingsWindowManager().handleEscapePress();
        var world = sc.mapSystem().getWorldMap();
        if (currentWorld != world) {
            if (currentWorld != null) {
                sc.errorDisplay().close();
                sc.notificationDisplay().clearActions();
            }
            currentWorld = world;
            focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2);
        }
        boolean menuBlocking = pause.menuOpen()
            || palette.isOpened()
            || scriptEditor.isOpen()
            || sc.uiServicesContainer().settingsWindowManager().hasOpenWindows()
            || sc.errorDisplay().isVisible();
        boolean interactive = !cameraLocked();
        if (interactive && !ImGui.getIO().getWantCaptureKeyboard() && Gdx.input.isKeyJustPressed(Input.Keys.F4)) {
            scriptEditor.open();
            interactive = false;
            menuBlocking = true;
        }
        tacticalMap.render(this, interactive);
        wireEditor.update(!menuBlocking && !ImGui.getIO().getWantCaptureKeyboard(), (tx, ty) -> {
            selectionX = tx;
            selectionY = ty;
        });
        if (interactive && !ImGui.getIO().getWantCaptureKeyboard()) {
            handleWorldShortcuts();
        }

        tempWorldMinVector.set(selectionX * GameConstants.TILE_WIDTH, selectionY * GameConstants.TILE_HEIGHT, 0);
        tempWorldMaxVector.set((selectionX + 1) * GameConstants.TILE_WIDTH, ((selectionY + 1) * GameConstants.TILE_HEIGHT), 0);
        camera.project(tempWorldMinVector);
        camera.project(tempWorldMaxVector);

        float screenHeight = Gdx.graphics.getHeight();
        float minX = tempWorldMinVector.x;
        float minY = screenHeight - tempWorldMaxVector.y;
        float maxX = tempWorldMaxVector.x;
        float maxY = screenHeight - tempWorldMinVector.y;

        try {
            if (!pause.menuOpen() && !scriptEditor.isOpen()) palette.update(selectionX, selectionY, maxX, maxY);
        } catch (GameException e) {
            var selected = sc.mapSystem().findEntity(selectionX, selectionY);
            if (selected != null && StructureComponent.mapper.has(selected))
                sc.errorDisplay().displayError(e, selected);
            else
                sc.errorDisplay().displayError(e);
        }

        boolean worldInteractive = interactive && !palette.isOpened() && !ImGui.getIO().getWantCaptureKeyboard();
        buildBar.render(palette, selectionX, selectionY, ranges, worldInteractive);
        production.drawOverlay();
        if (worldInteractive) drawWirePreview(screenHeight);
        wireEditor.drawOverlay(screenHeight);
        ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, 0xFF00A5FF, 0.0f, 0, 3.0f);

        renderSidePanel(world, screenHeight, interactive);
        transferPopup.render(interactive && !cameraLocked());
        scriptEditor.render();
        sc.uiServicesContainer().settingsWindowManager().render();
    }

    private void handleWorldShortcuts() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.I))
            palette.showMenu(new InventoryMenu(sc, selectionX, selectionY));
        if (Gdx.input.isKeyJustPressed(Input.Keys.G))
            palette.showMenu(() -> production.render(this));
        if (Gdx.input.isKeyJustPressed(Input.Keys.O)) production.cycle();
        if (Gdx.input.isKeyJustPressed(Input.Keys.HOME))
            focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2);
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) ranges = !ranges;
        if (!ImGui.getIO().getWantCaptureMouse() && !wireEditor.isConsumingLeftClick()
                && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            var coordinates = camera.unproject(tempCoordinatesVector.set(Gdx.input.getX(), Gdx.input.getY(), 0));
            int x = (int) Math.floor(coordinates.x / GameConstants.TILE_WIDTH);
            int y = (int) Math.floor(coordinates.y / GameConstants.TILE_HEIGHT);
            if (Utils.isInWorldBounds(x, y)) {
                if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT))
                    toggleLink(x, y);
                else {
                    selectionX = x;
                    selectionY = y;
                }
            }
        }
        int step = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) ? 10 : 1;
        int dx = (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) ? step : 0)
            - (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) ? step : 0);
        int dy = (Gdx.input.isKeyJustPressed(Input.Keys.UP) ? step : 0)
            - (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) ? step : 0);
        if (dx != 0 || dy != 0) {
            selectionX = Math.clamp(selectionX + dx, 0, GameConstants.WORLD_WIDTH - 1);
            selectionY = Math.clamp(selectionY + dy, 0, GameConstants.WORLD_HEIGHT - 1);
            float x = (selectionX + .5f) * GameConstants.TILE_WIDTH;
            float y = (selectionY + .5f) * GameConstants.TILE_HEIGHT;
            if (Math.abs(x - camera.position.x) > camera.viewportWidth * camera.zoom / 2 - GameConstants.TILE_WIDTH
                || Math.abs(y - camera.position.y) > camera.viewportHeight * camera.zoom / 2 - GameConstants.TILE_HEIGHT)
                focus(selectionX, selectionY);
        }
    }

    private void drawWirePreview(float screenHeight) {
        if (ImGui.getIO().getWantCaptureMouse()) return;
        if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && !Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) return;
        var from = sc.mapSystem().findEntity(selectionX, selectionY);
        if (from == null || !StructureComponent.mapper.has(from)) return;

        var worldMouse = camera.unproject(tempCoordinatesVector.set(Gdx.input.getX(), Gdx.input.getY(), 0));
        int hoverX = (int) Math.floor(worldMouse.x / GameConstants.TILE_WIDTH);
        int hoverY = (int) Math.floor(worldMouse.y / GameConstants.TILE_HEIGHT);
        if (!Utils.isInWorldBounds(hoverX, hoverY)) return;

        var fromPos = PositionComponent.mapper.get(from);
        var to = sc.mapSystem().findEntity(hoverX, hoverY);
        var toStruct = to == null ? null : StructureComponent.mapper.get(to);
        boolean bidirectional = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
        boolean hasPath;
        int color;
        String label;
        if (toStruct != null && to != from) {
            var toPos = PositionComponent.mapper.get(to);
            hasPath = fromPos != null && toPos != null
                    ? previewPath.route(fromPos, toPos)
                    : previewPath.routeTiles(selectionX, selectionY, hoverX, hoverY);
            var a = StructureComponent.mapper.get(from).structControl;
            var b = toStruct.structControl;
            boolean connected = bidirectional
                    ? (a.ports().canSendTo(b) && b.ports().canSendTo(a))
                    : a.ports().canSendTo(b);
            color = connected ? 0xE65050FF : (bidirectional ? 0xE6D6D952 : 0xE63DAEF2);
            String arrow = bidirectional ? " <-> " : " -> ";
            label = (connected ? "Disconnect" : "Connect") + arrow + StructureIcons.name(b);
        } else {
            hasPath = fromPos != null
                    ? previewPath.routeToTile(fromPos, hoverX, hoverY)
                    : previewPath.routeTiles(selectionX, selectionY, hoverX, hoverY);
            color = 0xAA9098A4;
            label = null;
        }
        if (!hasPath) return;

        int count = previewPath.pointCount();
        for (int i = 0; i < count; i++) {
            camera.project(tempWirePoint.set(previewPath.x(i), previewPath.y(i), 0));
            previewScreenX[i] = tempWirePoint.x;
            previewScreenY[i] = screenHeight - tempWirePoint.y;
        }

        var draw = ImGui.getBackgroundDrawList();
        for (int i = 0; i < count - 1; i++) {
            draw.addLine(previewScreenX[i], previewScreenY[i], previewScreenX[i + 1], previewScreenY[i + 1], color, 2.5f);
        }
        drawPreviewArrow(draw, previewScreenX[count - 2], previewScreenY[count - 2],
                previewScreenX[count - 1], previewScreenY[count - 1], color);
        if (bidirectional) {
            drawPreviewArrow(draw, previewScreenX[1], previewScreenY[1],
                    previewScreenX[0], previewScreenY[0], color);
        }
        if (label != null) {
            float tw = ImGui.calcTextSizeX(label);
            float th = ImGui.getTextLineHeight();
            float lx = previewScreenX[count - 1] + 10, ly = previewScreenY[count - 1] - th - 6;
            draw.addRectFilled(lx - 4, ly - 2, lx + tw + 4, ly + th + 2, 0xE5181C24);
            draw.addText(lx, ly, color, label);
        }
    }

    private static void drawPreviewArrow(imgui.ImDrawList draw, float fromX, float fromY, float toX, float toY, int color) {
        float dx = toX - fromX, dy = toY - fromY;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 12f) return;
        float ux = dx / len, uy = dy / len;
        float px = -uy, py = ux;
        float tipX = toX - ux * 6f, tipY = toY - uy * 6f;
        float baseX = tipX - ux * 10f, baseY = tipY - uy * 10f;
        draw.addTriangleFilled(tipX, tipY, baseX + px * 5f, baseY + py * 5f, baseX - px * 5f, baseY - py * 5f, color);
    }

    private void renderSidePanel(WorldMapTile[][] world, float screenHeight, boolean interactive) {
        float panelWidth = Math.min(Gdx.graphics.getWidth() - 24, Math.clamp(Gdx.graphics.getWidth() * .26f, 320, 380));
        float legendHeight = production.drawLegend(12, 12, panelWidth);
        ImGui.setNextWindowPos(12, 12 + legendHeight);
        ImGui.setNextWindowSizeConstraints(panelWidth, 0, panelWidth, Math.max(100, screenHeight - 160 - legendHeight));
        ImGui.begin("###poswindow", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoTitleBar);

        if (!pause.menuOpen()) {
            if (ImGui.button(pause.paused() ? "Resume [P]" : "Freeze [P]"))
                pause.toggleFreeze();
            ImGui.sameLine();
        }
        if (ImGui.button("Inventory [I]") && interactive)
            palette.showMenu(new InventoryMenu(sc, selectionX, selectionY));
        if (ImGui.smallButton("Stats [G]") && interactive)
            palette.showMenu(() -> production.render(this));
        ImGui.sameLine();
        production.controls(interactive);
        ImGui.beginDisabled(!interactive || palette.isOpened());
        if (ImGui.button("Scripts [F4]")) scriptEditor.open();
        ImGui.endDisabled();
        ImGui.separator();
        ImGui.beginDisabled(!interactive);
        if (ImGui.smallButton("Tech tree"))
            palette.showMenu(new TechnologyMenu(research, storage));
        if (ImGui.isItemHovered()) ImGui.setTooltip("View technologies and research progress.");
        ImGui.sameLine();
        if (ImGui.smallButton("Progression"))
            palette.showMenu(() -> ascension.render(this));
        if (ImGui.isItemHovered()) ImGui.setTooltip("View Project Ascension and district progress.");
        ImGui.endDisabled();
        ImGui.separator();
        var guideMenu = guide.render(this, interactive && !palette.isOpened());
        if (guideMenu != null) palette.showMenu(guideMenu);
        if (enemies != null) {
            float current = enemies.currentEmission();
            float limit = enemies.emissionLimit();
            float ratio = Math.clamp(current / limit, 0f, 1f);
            int r = ratio >= 0.85f || enemies.waveActive() ? 235 : ratio >= 0.6f ? 245 : 75;
            int g = ratio >= 0.85f || enemies.waveActive() ? 80 : ratio >= 0.6f ? 175 : 195;
            int b = ratio >= 0.85f || enemies.waveActive() ? 80 : ratio >= 0.6f ? 65 : 175;
            ImGui.pushStyleColor(ImGuiCol.PlotHistogram, r, g, b, 255);
            String label = "Emission   " + Math.round(current) + " / " + Math.round(limit)
                + (enemies.waveActive() ? "   [WAVE " + enemies.waveNumber() + "]" : "");
            ImGui.progressBar(ratio, -1, 18, label);
            ImGui.popStyleColor();
            if (ImGui.isItemHovered()) {
                ImGui.setTooltip("Active network emission triggers an enemy wave at the limit,\n"
                    + "then raises the limit by +" + Math.round(enemies.emissionLimitStep())
                    + ". Waves triggered: " + enemies.waveNumber());
            }
        }
        if (power.offline > 0)
            ImGui.textColored(255, 155, 90, 255, "Unpowered across base   " + power.offline);

        if (Utils.isInWorldBounds(selectionX, selectionY))
            inspector.render(world[selectionX][selectionY], selectionX, selectionY, interactive);

        ImGui.end();
    }
}
