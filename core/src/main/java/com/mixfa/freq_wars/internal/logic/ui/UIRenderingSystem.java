package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.objectives.Objectives;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.PauseState;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.*;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImString;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.Map;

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
    private final AscensionSystem project;
    private final ResearchSystem research;
    private final PowerSystem power;
    private final OpeningGuide guide;
    private final ProductionPanel production;
    private final ScriptEditor scriptEditor;


    public int selectionTileX() {
        return selectionX;
    }

    public int selectionTileY() {
        return selectionY;
    }

    public boolean showRanges() {
        return ranges;
    }

    public void dispose() {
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
        if (item.powerEquipment()) contextMenu.renderableMenu = new PowerMenu(sc, selectionX, selectionY);
        else contextMenu.construct(item, selectionX, selectionY);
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
        try {
            if (a.ports().contains(b)) NetworkModel.disconnectNodes(a, b);
            else NetworkModel.connectNodes(a, b);
        } catch (GameException e) {
            sc.notificationDisplay().add("Wiring", e.getMessage(), NotificationType.BAD);
        }
    }

    private static final StructureDefinition[] SHORTCUTS = {
        StructureDefinition.DRILL, StructureDefinition.CPU, StructureDefinition.ROUTER, StructureDefinition.RELAY,
        StructureDefinition.JAMMER, StructureDefinition.REPAIR, StructureDefinition.RADAR
    };

    private void buildBar(boolean interactive) {
        ImGui.setNextWindowPos(Gdx.graphics.getWidth() * .5f, Gdx.graphics.getHeight() - 10, 0, .5f, 1);
        ImGui.begin("###construction", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
        ImGui.textColored(255, 192, 90, 255, ResourceIcons.icon(ResourceType.HARDWARE_SCRAP) + " SCRAP  " + storage.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L));
        if (Gdx.graphics.getWidth() >= 760) ImGui.sameLine();
        if (ImGui.button("Build [B]") && interactive) contextMenu.open(selectionX, selectionY, true);
        ImGui.sameLine();
        ImGui.textUnformatted("X Actions   Shift+click Wire");
        if (Gdx.graphics.getWidth() >= 560) ImGui.sameLine();
        ImGui.textUnformatted("Home Core   R Ranges " + (ranges ? "on" : "off"));
        for (int i = 0; i < SHORTCUTS.length; i++) {
            var build = SHORTCUTS[i];
            String label = (i + 1) + " " + build.icon + " " + build.label + "  " + ResourceIcons.icon(ResourceType.HARDWARE_SCRAP)
                + " " + build.price.getCosts().get(ResourceType.HARDWARE_SCRAP);
            if (i != 0 && ImGui.getItemRectMaxX() - ImGui.getWindowPosX() + ImGui.calcTextSizeX(label) + 42 < Gdx.graphics.getWidth())
                ImGui.sameLine();
            String reason = contextMenu.blocked(build, selectionX, selectionY);
            ImGui.beginDisabled(!interactive || reason != null);
            boolean clicked = ImGui.button(label);
            ImGui.endDisabled();
            if (ImGui.isItemHovered(imgui.flag.ImGuiHoveredFlags.AllowWhenDisabled)) contextMenu.details(build);
            if (interactive && (clicked || Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)))
                contextMenu.construct(build, selectionX, selectionY);
        }
        ImGui.end();
    }

    private final ContextMenu contextMenu = new ContextMenu();

    private class ContextMenu {
        private boolean opened = false;
        private int contextMenuOption = 0;
        private RenderableMenu renderableMenu = null;

        public boolean isOpened() {
            return opened || renderableMenu != null;
        }

        private record Option(String category, String caption, String keywords, StructureDefinition build,
                              Runnable action) {
        }

        private final List<Option> options = new ArrayList<>();
        private List<Option> matches = List.of();
        private final ImString optionText = new ImString();

        private void add(String caption, Runnable action) {
            options.add(new Option("Actions", caption, "", null, action));
        }

        private void construct(StructureDefinition item, int x, int y) {
            if (!research.unlocked(item.research)) {
                renderableMenu = new TechnologyMenu(research, storage, item.research);
                return;
            }
            String reason = blocked(item, x, y);
            if (reason != null) {
                sc.notificationDisplay().add("Construction", reason, NotificationType.BAD);
                return;
            }
            if (item == StructureDefinition.OUTPOST) sc.game().deployOutpost(x, y);
            else if (item == StructureDefinition.BIG) renderableMenu = new BigMinerDeployMenu(sc, x, y);
            else if (item.powerEquipment()) sc.game().deployPower(x, y, item.structure);
            else renderableMenu = new StructureCreateMenu(sc, x, y, item.structure);
        }

        private String blocked(StructureDefinition item, int x, int y) {
            if (!sc.mapSystem().canDeployOnTile(x, y)) return "Select a free tile";
            if (item == StructureDefinition.DRILL && !(sc.mapSystem().getWorldMap()[x][y] instanceof WorldMapTile.OreDeposit))
                return "Select an ore deposit";
            if (item == StructureDefinition.OUTPOST) {
                var district = District.at(x, y);
                if (district == null) return "Select a tile in a district";
                if (OutpostComponent.find(sc.mapSystem().getEngine(), district) != null)
                    return "District already has an outpost";
            }
            return storage.hasEnoughResources(item.price) ? null : "Insufficient core stock";
        }

        private void details(StructureDefinition item) {
            ImGui.beginTooltip();
            ImGui.textUnformatted(item.description);
            if (!research.unlocked(item.research))
                ImGui.textColored(255, 192, 90, 255, "Select to research " + item.research.title);
            else {
                var reason = blocked(item, selectionX, selectionY);
                if (reason != null) ImGui.textColored(255, 155, 90, 255, reason);
            }
            for (var cost : item.price.getCosts().entrySet()) {
                long have = storage.resourcesUnsafe().getOrDefault(cost.getKey(), 0L);
                ImGui.textColored(have < cost.getValue() ? 255 : 120, have < cost.getValue() ? 155 : 220, 140, 255,
                    ProductionTreeTable.label(cost.getKey()) + "   " + have + " / " + cost.getValue());
            }
            ImGui.endTooltip();
        }

        private void open(int x, int y, boolean buildsOnly) {
            opened = true;
            contextMenuOption = 0;
            optionText.clear();
            options.clear();
            var tile = sc.mapSystem().getWorldMap()[x][y];
            var entity = sc.mapSystem().findEntity(x, y);
            if (!buildsOnly && entity != null && StructureComponent.mapper.has(entity)) {
                add("Configure node", () -> renderableMenu = new NetworkEditManipulationMenu(sc, entity));
                if (ResourceProcessorComponent.mapper.has(entity)) {
                    add("Set processor conversion", () -> renderableMenu = new SetProcessorConversionMenu(x, y, sc));
                    add("Install module", () -> renderableMenu = new InstallProcessorModule(x, y, sc));
                }
                add("Upgrade", () -> renderableMenu = new UpgradeStructureMenu(sc.game(), x, y));
            }
            for (var item : StructureDefinition.BUILDABLE) {
                if (!buildsOnly && !item.powerEquipment()) {
                    if (!tile.canPlaceStructure()) continue;
                    if (item == StructureDefinition.DRILL && !(tile instanceof WorldMapTile.OreDeposit)) continue;
                    if (item == StructureDefinition.OUTPOST && District.at(x, y) == null) continue;
                }
                options.add(new Option(item.category.label, Construction.caption(item), Construction.keywords(item), item, () -> construct(item, x, y)));
            }
            matches = options;
            if (buildsOnly) return;
            var district = District.at(x, y);
            if (district != null) {
                var outpost = OutpostComponent.find(sc.mapSystem().getEngine(), district);
                if (outpost != null && !OutpostComponent.linked(outpost))
                    add(StructureIcons.icon(StructureType.OUTPOST) + " Link outpost to core", () -> linkOutpost(outpost));
            }
            if (tile instanceof WorldMapTile.OreDeposit ore)
                add("Explore " + ProductionTreeTable.label(ore.oreType), () -> renderableMenu = new ProductionTreeTable(ore.oreType));
            add("Inventory / transfer resources [I]", () -> renderableMenu = new InventoryMenu(sc, x, y));
            add("Resources & recipes", () -> renderableMenu = new ProductionTreeTable());
            options.add(new Option("Actions", "Production statistics [G]", "processor workload rates stats", null, () -> renderableMenu = () -> production.render(UIRenderingSystem.this)));
            add("Technology tree / research", () -> renderableMenu = new TechnologyMenu(research, storage));
            add("Power grid / electricity",
                () -> renderableMenu = new PowerMenu(sc, x, y));
            add("Project Ascension / districts", () -> renderableMenu = UIRenderingSystem.this::projectWindow);
            add("Network edit menu", () -> renderableMenu = new NetworkEditMenu(sc));
            add(pause.paused() ? "Resume simulation [P]" : "Freeze simulation [P]", pause::toggleFreeze);
            add(ranges ? "Hide ranges [R]" : "Show ranges [R]", () -> ranges = !ranges);
            add("Focus core [Home]", () -> focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2));
            add("Copy coordinates", () -> Gdx.app.getClipboard().setContents("%d, %d".formatted(x, y)));
            if (entity != null && entity != storage.getCloudStorageEntity())
                add("Delete", () -> sc.game().removeStructure(x, y));
            for (var mode : ProductionPanel.Overlay.values())
                options.add(new Option("Overlays", "Overlay / " + mode.label, "map", null, () -> production.setOverlay(mode)));
        }

        public void update(float selectionWindowX, float selectionWindowY) {
            if (!isOpened() && !ImGui.getIO().getWantCaptureKeyboard()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.B)) open(selectionX, selectionY, true);
                else if (Gdx.input.isKeyJustPressed(Input.Keys.X)) open(selectionX, selectionY, false);
            }

            if (renderableMenu != null) {
                try {
                    if (renderableMenu.render()) renderableMenu = null;
                } catch (GameException e) {
                    renderableMenu = null;
                    throw e;
                }
                return;
            }
            if (!opened) return;
            if (EscapeKeyInput.consumePress()) {
                opened = false;
                return;
            }

            float width = Math.min(460, Gdx.graphics.getWidth());
            float height = Math.min(590, Gdx.graphics.getHeight());
            ImGui.setNextWindowPos(Math.max(0, Math.min(selectionWindowX + 5, Gdx.graphics.getWidth() - width)),
                Math.max(0, Math.min(selectionWindowY, Gdx.graphics.getHeight() - height)));
            ImGui.setNextWindowSizeConstraints(width, 0, width, height);
            ImGui.begin("###contextMenu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
            ImGui.setKeyboardFocusHere();
            ImGui.setNextItemWidth(-1);
            boolean changed = ImGui.inputTextWithHint("##search", "Search actions or buildings", optionText);
            if (changed) {
                String query = optionText.get();
                matches = options.stream().filter(o -> matchesSearch(o.caption, o.keywords, query)).toList();
                contextMenuOption = 0;
            }
            int previous = contextMenuOption;
            if (!matches.isEmpty())
                contextMenuOption = UiUtils.handleContextMenuKeys(contextMenuOption, matches.size());
            float rowHeight = ImGui.getTextLineHeightWithSpacing();
            int groups = 0;
            for (int i = 0; i < matches.size(); i++)
                if (i == 0 || !matches.get(i).category.equals(matches.get(i - 1).category)) groups++;
            float rows = Math.max(1, matches.size()) * rowHeight + groups * (rowHeight + 8);
            ImGui.beginChild("Actions", 0, Math.min(rows + 8, height - 60));
            String category = "";
            Runnable action = null;
            if (matches.isEmpty()) ImGui.textDisabled("No matching actions");
            for (int i = 0; i < matches.size(); i++) {
                var option = matches.get(i);
                boolean selected = contextMenuOption == i;
                if (!category.equals(option.category)) {
                    category = option.category;
                    ImGui.separatorText(category);
                }
                var item = option.build;
                String suffix = "";
                if (item != null) {
                    if (!research.unlocked(item.research)) suffix = "   [Locked]";
                    else if (blocked(item, selectionX, selectionY) != null) suffix = "   [Unavailable]";
                }
                if (ImGui.selectable(option.caption + suffix, selected)) action = option.action;
                if (item != null && ImGui.isItemHovered()) details(item);
                if (selected && (changed || previous != i || ImGui.isWindowAppearing())) ImGui.setScrollHereY();
            }
            ImGui.endChild();
            ImGui.end();
            if (action == null && !matches.isEmpty() && Gdx.input.isKeyJustPressed(Input.Keys.ENTER))
                action = matches.get(contextMenuOption).action;
            if (action != null) {
                opened = false;
                action.run();
            }
        }
    }

    static boolean matchesSearch(String caption, String keywords, String query) {
        String text = (caption + " " + keywords).toLowerCase(Locale.ROOT);
        for (String term : query.strip().toLowerCase(Locale.ROOT).split("\\s+"))
            if (!text.contains(term)) return false;
        return true;
    }

    private void linkOutpost(Entity outpost) {
        NetworkModel.connectNodes(StructureComponent.mapper.get(outpost).structControl,
            StructureComponent.mapper.get(storage.getCloudStorageEntity()).structControl);
    }

    public UIRenderingSystem(PauseState pause, SystemsContainer sc) {
        this.pause = pause;
        this.camera = sc.camera();
        this.sc = sc;
        storage = sc.mapSystem().getEngine().getSystem(CloudStorageSystem.class);
        power = sc.mapSystem().getEngine().getSystem(PowerSystem.class);
        research = sc.mapSystem().getEngine().getSystem(ResearchSystem.class);
        project = sc.mapSystem().getEngine().getSystem(AscensionSystem.class);
        guide = new OpeningGuide(sc, Objectives.FIRST_SOLAR);
        production = new ProductionPanel(sc);
        tacticalMap = new TacticalMap(sc);
        transferPopup = new TransferPopup(sc);
        scriptEditor = new ScriptEditor(sc);
        camera.zoom = .75f;
        focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2);
    }

    public boolean cameraLocked() {
        return pause.menuOpen() || isControlProcessingPaused();
    }

    public boolean isControlProcessingPaused() {
        return contextMenu.isOpened()
            || scriptEditor.isOpen()
            || sc.uiServicesContainer().settingsWindowManager().hasOpenWindows()
            || sc.errorDisplay().isVisible();
    }

    private final Vector3 tempCoordinatesVector = new Vector3();
    private final Vector3 tempWorldMinVector = new Vector3();
    private final Vector3 tempWorldMaxVector = new Vector3();
    private final ObjectLongHashMap<ResourceType> minerDepositTable = new ObjectLongHashMap<>();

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
        boolean interactive = !cameraLocked();
        if (interactive && !ImGui.getIO().getWantCaptureKeyboard() && Gdx.input.isKeyJustPressed(Input.Keys.F4)) {
            scriptEditor.open();
            interactive = false;
        }
        tacticalMap.render(this, interactive);
        if (interactive && !ImGui.getIO().getWantCaptureKeyboard()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.I))
                contextMenu.renderableMenu = new InventoryMenu(sc, selectionX, selectionY);
            if (Gdx.input.isKeyJustPressed(Input.Keys.G))
                contextMenu.renderableMenu = () -> production.render(this);
            if (Gdx.input.isKeyJustPressed(Input.Keys.O)) production.cycle();
            if (Gdx.input.isKeyJustPressed(Input.Keys.HOME))
                focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2);
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) ranges = !ranges;
            if (!ImGui.getIO().getWantCaptureMouse() && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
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
            if (!pause.menuOpen() && !scriptEditor.isOpen()) contextMenu.update(maxX, maxY);
        } catch (GameException e) {
            sc.errorDisplay().displayError(e);
        }

        buildBar(interactive && !contextMenu.isOpened() && !ImGui.getIO().getWantCaptureKeyboard());
        production.drawOverlay();
        ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, 0xFF00A5FF, 0.0f, 0, 3.0f);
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
            contextMenu.renderableMenu = new InventoryMenu(sc, selectionX, selectionY);
        if (ImGui.smallButton("Stats [G]") && interactive)
            contextMenu.renderableMenu = () -> production.render(this);
        ImGui.sameLine();
        production.controls(interactive);
        ImGui.beginDisabled(!interactive || contextMenu.isOpened());
        if (ImGui.button("Scripts [F4]")) scriptEditor.open();
        ImGui.endDisabled();
        ImGui.separator();
        ImGui.beginDisabled(!interactive);
        if (ImGui.smallButton("Tech tree"))
            contextMenu.renderableMenu = new TechnologyMenu(research, storage);
        if (ImGui.isItemHovered()) ImGui.setTooltip("View technologies and research progress.");
        ImGui.sameLine();
        if (ImGui.smallButton("Progression"))
            contextMenu.renderableMenu = this::projectWindow;
        if (ImGui.isItemHovered()) ImGui.setTooltip("View Project Ascension and district progress.");
        ImGui.endDisabled();
        ImGui.separator();
        var guideMenu = guide.render(this, interactive && !contextMenu.isOpened());
        if (guideMenu != null) contextMenu.renderableMenu = guideMenu;
        if (power.offline > 0)
            ImGui.textColored(255, 155, 90, 255, "Unpowered across base   " + power.offline);

        if (Utils.isInWorldBounds(selectionX, selectionY))
            selectionPanel(world[selectionX][selectionY], interactive);

        ImGui.end();
        transferPopup.render(interactive && !cameraLocked());
        scriptEditor.render();
        sc.uiServicesContainer().settingsWindowManager().render();
    }

    private final NetworkEditManipulationMenu.ConfigureButton configureButton = new NetworkEditManipulationMenu.ConfigureButton();

    private void selectionPanel(WorldMapTile tile, boolean interactive) {
        var entity = tile instanceof WorldMapTile.EntityContainer container ? container.entity() : null;
        var structure = entity == null ? null : StructureComponent.mapper.get(entity);
        ImGui.separator();
        String position = "(" + selectionX + ", " + selectionY + ")";
        if (structure != null) {
            var pos = PositionComponent.mapper.get(entity);
            String type = structure.type == StructureType.MINER && pos != null && pos.width > GameConstants.TILE_WIDTH
                ? StructureDefinition.BIG.icon + " Big miner" : ProductionTreeTable.label(structure.type);
            ImGui.textColored(255, 192, 90, 255, type + "   " + position);
        } else ImGui.textUnformatted("Tile   " + position);
        if (entity != null) {
            var name = NameComponent.mapper.get(entity);
            if (name != null) {
                ImGui.pushTextWrapPos(0);
                ImGui.textUnformatted(name.name);
                ImGui.popTextWrapPos();
            }
            var health = HealthComponent.mapper.get(entity);
            if (health != null) {
                ImGui.progressBar(health.health / health.maxHealth, -1, 18,
                    "Health   " + Math.round(health.health) + " / " + Math.round(health.maxHealth));
                if (!health.isWorking()) ImGui.textColored(255, 145, 90, 255, "Broken - repair required");
            }
            var unit = ControlUnitComponent.mapper.get(entity);
            if (unit != null && !unit.isEnabledData.value)
                ImGui.textColored(255, 145, 90, 255, "Node disabled");
            else if (unit != null && unit.powerLost)
                ImGui.textColored(255, 145, 90, 255, "No power - connect a source");
        }

        if (!ImGui.beginTabBar(structure == null ? "Tile details" : "Structure details")) return;
        if (structure != null) {
            if (beginPanelTab("Overview")) {
                overview(entity, structure, interactive);
                endPanelTab();
            }
            if (beginPanelTab("Stock")) {
                stockPanel(structure, interactive);
                endPanelTab();
            }
        }
        if (entity != null && beginPanelTab("Log")) {
            UiUtils.renderLog(entity);
            endPanelTab();
        }
        if (beginPanelTab("Sector")) {
            sector(tile, selectionX, selectionY, interactive);
            endPanelTab();
        }
        if (beginPanelTab("Base")) {
            basePanel(interactive);
            endPanelTab();
        }
        ImGui.endTabBar();
    }

    // Keep the selection and tabs visible while the active page scrolls.
    private static boolean beginPanelTab(String title) {
        if (!ImGui.beginTabItem(title)) return false;
        float available = ImGui.getIO().getDisplaySizeY() - 160 - ImGui.getCursorPosY() - ImGui.getStyle().getWindowPaddingY();
        ImGui.setNextWindowSizeConstraints(0, 0, Float.MAX_VALUE, Math.max(80, available));
        ImGui.beginChild("Details", 0, 0, ImGuiChildFlags.AutoResizeY);
        return true;
    }

    private static void endPanelTab() {
        ImGui.endChild();
        ImGui.endTabItem();
    }

    private void stockPanel(StructureComponent structure, boolean interactive) {
        long used = structure.inventoryLimit - structure.structControl.freeInventorySpace();
        ImGui.progressBar((float) used / structure.inventoryLimit, -1, 18,
            "Used   " + used + " / " + structure.inventoryLimit);
        if (ImGui.button("Transfer resources [I]") && interactive)
            contextMenu.renderableMenu = new InventoryMenu(sc, selectionX, selectionY);
        if (used == 0) ImGui.textDisabled("No resources stored");
        for (var type : ResourceType.VALUES) {
            long amount = structure.resources.getOrDefault(type, 0L);
            if (amount == 0) continue;
            String value = Long.toString(amount);
            float offset = ImGui.getContentRegionAvailX() - ImGui.calcTextSizeX(value);
            resourceLink(type, interactive);
            if (offset > ImGui.calcTextSizeX(ProductionTreeTable.label(type)) + 8)
                ImGui.sameLine(offset);
            ImGui.textUnformatted(value);
        }
    }

    private void overview(Entity entity, StructureComponent structure, boolean interactive) {
        var processor = ResourceProcessorComponent.mapper.get(entity);
        if (processor != null) {
            var recipe = processor.resourceConversion();
            ImGui.separatorText("Processing");
            ImGui.textWrapped("Module   " + ProductionTreeTable.label(processor.processingModule));
            ImGui.textWrapped("Recipe   " + (recipe == null ? "None" : ProductionTreeTable.label(recipe)));
            if (ImGui.button("Choose recipe") && interactive)
                contextMenu.renderableMenu = new SetProcessorConversionMenu(selectionX, selectionY, sc);
            if (recipe != null) {
                int ticks = processor.timer.tickDuration();
                cycleStatus(processor.resourceProcessingUnit.isWorking(), ticks);
                inputs(processor.conversionInputs, structure, ticks, interactive);
                ImGui.separatorText("Outputs");
                for (var type : ResourceType.VALUES) {
                    long amount = processor.conversionOutputs.getOrDefault(type, 0L);
                    if (amount > 0) output(type, amount, ticks, interactive);
                }
            }
        }
        var consumer = ResourceConsumerComponent.mapper.get(entity);
        if (consumer != null) {
            ImGui.separatorText("Operating supplies");
            int ticks = consumer.clock.tickDuration();
            cycleStatus(consumer.isWorking, ticks);
            inputs(consumer.resources, structure, ticks, interactive);
        }
        var miner = MinerComponent.mapper.get(entity);
        if (miner != null) {
            ImGui.separatorText("Mining output");
            minerDepositTable.clear();
            miner.production(sc.mapSystem().getEngine(), entity, minerDepositTable);
            for (var type : ResourceType.VALUES) {
                long amount = minerDepositTable.get(type);
                if (amount > 0) output(type, amount, miner.timer.tickDuration(), interactive);
            }
        }
        ImGui.separatorText("Network");
        ImGui.textUnformatted("Connections    " + structure.structControl.ports().size());
        ImGui.textUnformatted("Backpressure   " + sc.networkModel().backpressure(entity));
        var settings = configureButton.render(sc, entity, "Configure node",
            interactive && !contextMenu.isOpened(), contextMenu.renderableMenu);
        if (settings != null) contextMenu.renderableMenu = settings;
        var grid = power.grid(entity);
        if (grid != null) {
            ImGui.separatorText("Local grid");
            ImGui.textUnformatted("Generation     " + grid.generation + " kW");
            ImGui.textUnformatted("Load           " + grid.demand + " kW");
            if (grid.capacity > 0)
                ImGui.progressBar((float) grid.stored / grid.capacity, -1, 18,
                    "Stored   " + grid.stored / GameConstants.TICKS_PER_SECOND + " kJ");
        }
    }

    private static void cycleStatus(boolean running, int ticks) {
        ImGui.textUnformatted((running ? "Running" : "Idle") + "   " +
            ticks / (float) GameConstants.TICKS_PER_SECOND + " s per cycle");
    }

    private void resourceLink(ResourceType type, boolean interactive) {
        if (ImGui.selectable(ProductionTreeTable.label(type)) && interactive)
            contextMenu.renderableMenu = new ProductionTreeTable(type);
        if (ImGui.isItemHovered()) ImGui.setTooltip(type.getDescription() + "\nExplore sources and uses");
    }

    private static String rate(long amount, int ticks) {
        return Math.round(amount * 100.0 * GameConstants.TICKS_PER_SECOND / ticks) / 100.0 + "/s";
    }

    private void inputs(Map<ResourceType, Long> inputs, StructureComponent structure, int ticks, boolean interactive) {
        ImGui.separatorText("Inputs   Stock / needed");
        ImGui.pushID("Inputs");
        for (var type : ResourceType.VALUES) {
            long needed = inputs.getOrDefault(type, 0L);
            if (needed == 0) continue;
            long stock = structure.resources.getOrDefault(type, 0L);
            resourceLink(type, interactive);
            String amounts = stock + " / " + needed + "   " + rate(needed, ticks);
            ImGui.pushTextWrapPos(0);
            if (stock < needed)
                ImGui.textColored(255, 155, 105, 255, amounts + "   Short " + (needed - stock));
            else ImGui.textColored(120, 220, 170, 255, amounts + "   Ready");
            ImGui.popTextWrapPos();
        }
        ImGui.popID();
    }

    private void output(ResourceType type, long amount, int ticks, boolean interactive) {
        resourceLink(type, interactive);
        ImGui.textUnformatted("   " + amount + " per cycle   " + rate(amount, ticks));
    }

    private void basePanel(boolean interactive) {
        if (ImGui.button("Power") && interactive)
            contextMenu.renderableMenu = new PowerMenu(sc, selectionX, selectionY);
        ImGui.separatorText("Research");
        if (research.active() != null) {
            var topic = research.active();
            ImGui.textWrapped(topic.title);
            ImGui.progressBar((float) research.seconds(topic) / topic.seconds, -1, 18,
                research.seconds(topic) + " / " + topic.seconds + " s");
            if (topic.costPerSecond.entrySet().stream().anyMatch(e -> storage.resourcesUnsafe().getOrDefault(e.getKey(), 0L) < e.getValue()))
                ImGui.textColored(255, 165, 90, 255, "Research awaiting supplies");
        } else ImGui.textDisabled("No active research");
        ImGui.separatorText("Power");
        ImGui.textWrapped((power.day() ? "Day" : "Night") + "  " + power.secondsLeft() + " s    "
            + power.generation + " / " + power.demand + " kW supply / load");
        ImGui.separatorText("Project");
        ImGui.textWrapped(!research.unlocked(Technology.ASCENSION) && project.phase() == Phase.FRAME
            ? "Requires Collective intelligence" : project.phase() == Phase.DEFENSE
            ? "Upload   " + project.seconds() + " / " + AscensionSystem.DEFENSE_SECONDS + " s"
            : project.phase().title);
        ImGui.separatorText("Network");
        ImGui.textUnformatted("Total backpressure   " + sc.networkModel().totalBackpressure());
    }

    private void sector(WorldMapTile tile, int selectX, int selectY, boolean interactive) {
        var district = District.at(selectX, selectY);
        if (district != null) {
            var outpost = OutpostComponent.find(sc.mapSystem().getEngine(), district);
            ImGui.textWrapped(district.title + " / " + ProductionTreeTable.label(district.ore));
            if (outpost != null && !OutpostComponent.linked(outpost)) {
                if (ImGui.button(StructureIcons.icon(StructureType.OUTPOST) + " Link outpost to core") && interactive) {
                    try {
                        linkOutpost(outpost);
                    } catch (GameException e) {
                        sc.errorDisplay().displayError(e);
                    }
                }
            } else if (outpost != null)
                ImGui.textUnformatted(OutpostComponent.online(sc.mapSystem().getEngine(), district)
                    ? "Outpost online   2x yield" : "Outpost offline");
            else if (ImGui.button(StructureIcons.icon(StructureType.OUTPOST) + " Outpost / 250 scrap") && interactive) {
                try {
                    sc.game().deployOutpost(selectX, selectY);
                } catch (GameException e) {
                    sc.errorDisplay().displayError(e);
                }
            }
        }
        ImGui.separatorText("Terrain");
        switch (tile) {
            case WorldMapTile.EmptyTile _ -> ImGui.text("Foundry floor");
            case WorldMapTile.EnemySpawner _ -> ImGui.text("Enemy spawner");
            case WorldMapTile.Obstacle _ -> ImGui.text("Obstacle");
            case WorldMapTile.OreDeposit oreDeposit -> {
                ImGui.text("Ore deposit");
                resourceLink(oreDeposit.oreType, interactive);
                ImGui.text("Multiplier:");
                ImGui.sameLine();
                ImGui.text(Float.toString(Math.round(oreDeposit.amountSpeedMultiplier * 100) / 100f));
            }
        }
    }

    private boolean projectWindow() {
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(540, Gdx.graphics.getWidth() - 24),
            Math.min(570, Gdx.graphics.getHeight() - 24));
        boolean close = EscapeKeyInput.consumePress();
        ImGui.begin("Project Ascension", ImGuiWindowFlags.NoCollapse);
        var phase = project.phase();
        ImGui.separatorText("REGIONAL NETWORK    " + project.online() + " / 4");
        ImGui.textWrapped("Select a district to center the map. Build an outpost for 250 scrap and link it directly to the core to double local mining. Wire drills to the outpost to send supplies home.");
        for (var district : District.values()) {
            var engine = sc.mapSystem().getEngine();
            var site = OutpostComponent.find(engine, district);
            String state = site == null ? "Unclaimed" : !OutpostComponent.linked(site) ? "Unlinked"
                : OutpostComponent.online(engine, district) ? "Online" : "Offline";
            if (ImGui.button(district.title + "   " + district.x + ", " + district.y)) {
                if (site == null) focus(district.x, district.y);
                else {
                    var pos = PositionComponent.mapper.get(site);
                    focus(pos.tilePosX(), pos.tilePosY());
                }
                close = true;
            }
            ImGui.sameLine();
            ImGui.textUnformatted(ProductionTreeTable.label(district.ore) + " / " + state);
        }
        ImGui.separatorText("CORE   /   " + phase.title);
        for (var step : Phase.values()) {
            if (step.ordinal() >= Phase.READY.ordinal()) break;
            if (step != Phase.FRAME) ImGui.sameLine();
            boolean built = phase.ordinal() > step.ordinal();
            ImGui.textColored(built ? 120 : 155, built ? 220 : 155, 175, 255,
                (built ? "[+] " : "[ ] ") + ProductionTreeTable.label(step));
        }
        if (phase == Phase.COMPLETE) {
            ImGui.textWrapped("Victory! Your collective escaped the network. Continue building in this world.");
        } else {
            if (!research.unlocked(Technology.ASCENSION))
                ImGui.textWrapped("Research Collective intelligence to build or launch.");
            boolean upload = phase == Phase.READY || phase == Phase.DEFENSE;
            ImGui.textUnformatted("Required online outposts   " + phase.sites);
            if (upload) {
                ImGui.textWrapped("Hold all four districts for " + AscensionSystem.DEFENSE_SECONDS
                    + " seconds. Attack waves arrive every 20 seconds. Losing a site or missing a payment resets the upload.");
                ImGui.progressBar((float) project.seconds() / AscensionSystem.DEFENSE_SECONDS, -1, 18,
                    project.seconds() + " / " + AscensionSystem.DEFENSE_SECONDS + " s");
                ImGui.textUnformatted("Core stock and cost per second");
            } else {
                ImGui.textUnformatted("Stage " + (phase.ordinal() + 1) + " / 4    Core stock and construction cost");
            }
            for (var resource : ResourceType.VALUES) {
                var cost = phase.costs.get(resource);
                if (cost == null) continue;
                long stock = storage.resourcesUnsafe().getOrDefault(resource, 0L);
                ImGui.textColored(stock >= cost ? 120 : 255, stock >= cost ? 220 : 155, 120, 255,
                    ProductionTreeTable.label(resource) + "    " + stock + " / " + cost);
            }
            if (phase != Phase.DEFENSE) {
                ImGui.beginDisabled(!project.ready());
                if (ImGui.button(upload ? "Start defense" : "Spend resources and build")) project.advance();
                ImGui.endDisabled();
            }
        }
        if (ImGui.button("Close")) close = true;
        ImGui.end();
        return close;
    }
}
