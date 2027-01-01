package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.PauseState;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.*;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import imgui.ImGui;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImString;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class CommandPaletteMenu {
    record Option(String category, String caption, String keywords, StructureDefinition build,
                  Runnable action) {
    }

    private final SystemsContainer sc;
    private final PauseState pause;
    private final CloudStorageSystem storage;
    private final ResearchSystem research;
    private final ProductionPanel production;
    private final AscensionWindow ascension;
    private final UIRenderingSystem ui;

    private boolean opened = false;
    private boolean focusSearch = false;
    private boolean openedThisFrame = false;
    private int selectedIndex = 0;
    private RenderableMenu renderableMenu = null;
    private final List<Option> options = new ArrayList<>();
    private List<Option> matches = List.of();
    private final ImString optionText = new ImString();

    CommandPaletteMenu(SystemsContainer sc, PauseState pause, CloudStorageSystem storage,
                       ResearchSystem research, ProductionPanel production,
                       AscensionWindow ascension, UIRenderingSystem ui) {
        this.sc = sc;
        this.pause = pause;
        this.storage = storage;
        this.research = research;
        this.production = production;
        this.ascension = ascension;
        this.ui = ui;
    }

    boolean isOpened() {
        return opened || renderableMenu != null;
    }

    RenderableMenu activeMenu() {
        return renderableMenu;
    }

    void showMenu(RenderableMenu menu) {
        if (renderableMenu == menu) return;
        closeActiveMenu();
        this.renderableMenu = menu;
    }

    private void closeActiveMenu() {
        if (renderableMenu != null) {
            renderableMenu.close();
            renderableMenu = null;
        }
    }

    void construct(StructureDefinition item, int x, int y) {
        if (!research.unlocked(item.research)) {
            showMenu(new TechnologyMenu(research, storage, item.research));
            return;
        }
        String reason = item.buildError(sc.mapSystem(), storage, x, y);
        if (reason != null) {
            sc.notificationDisplay().addForTile(item.label, x, y, "Construction", reason, NotificationType.BAD);
            return;
        }
        if (item == StructureDefinition.OUTPOST) sc.game().deployOutpost(x, y);
        else if (item == StructureDefinition.BIG) showMenu(new BigMinerDeployMenu(sc, x, y));
        else if (item.powerEquipment()) sc.game().deployPower(x, y, item.structure);
        else showMenu(new StructureCreateMenu(sc, x, y, item.structure));
    }

    void details(StructureDefinition item, int x, int y) {
        ImGui.beginTooltip();
        ImGui.textUnformatted(item.description);
        if (!research.unlocked(item.research))
            ImGui.textColored(255, 192, 90, 255, "Select to research " + item.research.title);
        else {
            var reason = item.buildError(sc.mapSystem(), storage, x, y);
            if (reason != null) ImGui.textColored(255, 155, 90, 255, reason);
        }
        for (var cost : item.price.getCosts().entrySet()) {
            long have = storage.resourcesUnsafe().getOrDefault(cost.getKey(), 0L);
            ImGui.textColored(have < cost.getValue() ? 255 : 120, have < cost.getValue() ? 155 : 220, 140, 255,
                ProductionTreeTable.label(cost.getKey()) + "   " + have + " / " + cost.getValue());
        }
        ImGui.endTooltip();
    }

    private void add(String caption, Runnable action) {
        options.add(new Option("Actions", caption, "", null, action));
    }

    void open(int x, int y, boolean buildsOnly) {
        opened = true;
        focusSearch = true;
        openedThisFrame = true;
        selectedIndex = 0;
        optionText.clear();
        options.clear();
        var tile = sc.mapSystem().getWorldMap()[x][y];
        var entity = sc.mapSystem().findEntity(x, y);
        if (!buildsOnly && entity != null && StructureComponent.mapper.has(entity)) {
            long repairCost = sc.structureUpdateSystem().repairCost(entity);
            if (repairCost > 0) {
                add("Repair (" + repairCost + " Hardware scrap)", () -> {
                    try {
                        sc.structureUpdateSystem().repairStructure(entity);
                    } catch (GameException e) {
                        sc.errorDisplay().displayError(e, entity);
                    }
                });
            }
            add("Configure node", () -> renderableMenu = new NetworkEditManipulationMenu(sc, entity));
            if (ResourceProcessorComponent.mapper.has(entity)) {
                add("Set processor conversion", () -> renderableMenu = new SetProcessorConversionMenu(x, y, sc));
                add("Install module", () -> renderableMenu = new InstallProcessorModule(x, y, sc));
            }
            add("Upgrade", () -> showMenu(new UpgradeStructureMenu(sc, x, y)));
        }
        for (var item : StructureDefinition.BUILDABLE) {
            if (!buildsOnly && !item.powerEquipment()) {
                if (!tile.canPlaceStructure()) continue;
                if (item == StructureDefinition.DRILL && !(tile instanceof WorldMapTile.OreDeposit)) continue;
                if (item == StructureDefinition.OUTPOST && District.at(x, y) == null) continue;
            }
            options.add(new Option(item.category.label, Construction.caption(item), Construction.keywords(item),
                item, () -> construct(item, x, y)));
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
        options.add(new Option("Actions", "Production statistics [G]", "processor workload rates stats", null,
            () -> renderableMenu = () -> production.render(ui)));
        add("Technology tree / research", () -> renderableMenu = new TechnologyMenu(research, storage));
        add("Power grid / electricity", () -> renderableMenu = new PowerMenu(sc, x, y));
        int damagedCount = sc.structureUpdateSystem().damagedStructureCount();
        if (damagedCount > 0) {
            long totalCost = sc.structureUpdateSystem().totalRepairCost();
            add("Repair all damaged (" + damagedCount + ", " + totalCost + " Hardware scrap)", () -> {
                try {
                    sc.structureUpdateSystem().repairAllStructures();
                } catch (GameException e) {
                    sc.errorDisplay().displayError(e);
                }
            });
        }
        add("Project Ascension / districts", () -> renderableMenu = () -> ascension.render(ui));
        add("Network edit menu", () -> renderableMenu = new NetworkEditMenu(sc));
        add(pause.paused() ? "Resume simulation [P]" : "Freeze simulation [P]", pause::toggleFreeze);
        add(ui.showRanges() ? "Hide ranges [R]" : "Show ranges [R]", ui::toggleRanges);
        add("Focus core [Home]", () -> ui.focus(GameConstants.WORLD_WIDTH / 2, GameConstants.WORLD_HEIGHT / 2));
        add("Copy coordinates", () -> Gdx.app.getClipboard().setContents("%d, %d".formatted(x, y)));
        if (entity != null && entity != storage.getCloudStorageEntity())
            add("Delete", () -> sc.game().removeStructure(x, y));
        for (var mode : ProductionPanel.Overlay.values())
            options.add(new Option("Overlays", "Overlay / " + mode.label, "map", null, () -> production.setOverlay(mode)));
    }

    void linkOutpost(Entity outpost) {
        NetworkModel.connectNodes(StructureComponent.mapper.get(outpost).structControl,
            StructureComponent.mapper.get(storage.getCloudStorageEntity()).structControl);
    }

    void openOptions(List<Option> entries) {
        opened = true;
        focusSearch = true;
        openedThisFrame = true;
        selectedIndex = 0;
        optionText.clear();
        options.clear();
        options.addAll(entries);
        matches = options;
    }

    void update(int selectionX, int selectionY, float selectionWindowX, float selectionWindowY) {
        if (!isOpened() && !ImGui.getIO().getWantCaptureKeyboard()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.B)) open(selectionX, selectionY, true);
            else if (Gdx.input.isKeyJustPressed(Input.Keys.X)) open(selectionX, selectionY, false);
        }

        if (renderableMenu != null) {
            try {
                if (renderableMenu.render()) closeActiveMenu();
            } catch (GameException e) {
                closeActiveMenu();
                throw e;
            }
            return;
        }
        if (!opened) return;
        if (EscapeKeyInput.consumePress()) {
            opened = false;
            return;
        }

        renderMenu(selectionX, selectionY, selectionWindowX, selectionWindowY,
            Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    void renderMenu(int selectionX, int selectionY, float selectionWindowX, float selectionWindowY,
                    float screenWidth, float screenHeight) {
        if (!opened) return;
        float width = Math.min(460, screenWidth);
        float height = Math.min(590, screenHeight);
        ImGui.setNextWindowPos(Math.max(0, Math.min(selectionWindowX + 5, screenWidth - width)),
            Math.max(0, Math.min(selectionWindowY, screenHeight - height)));
        ImGui.setNextWindowSizeConstraints(width, 0, width, height);
        ImGui.begin("###contextMenu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
        if (focusSearch) {
            ImGui.setKeyboardFocusHere();
            focusSearch = false;
        }
        ImGui.setNextItemWidth(-1);
        boolean changed = ImGui.inputTextWithHint("##search", "Search actions or buildings", optionText);
        if (changed) {
            String query = optionText.get();
            matches = options.stream().filter(o -> matchesSearch(o.caption, o.keywords, query)).toList();
            selectedIndex = 0;
        }
        int previous = selectedIndex;
        if (!matches.isEmpty() && Gdx.input != null)
            selectedIndex = UiUtils.handleContextMenuKeys(selectedIndex, matches.size());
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
            boolean selected = selectedIndex == i;
            if (!category.equals(option.category)) {
                category = option.category;
                ImGui.separatorText(category);
            }
            var item = option.build;
            String suffix = "";
            if (item != null) {
                if (!research.unlocked(item.research)) suffix = "   [Locked]";
                else if (item.buildError(sc.mapSystem(), storage, selectionX, selectionY) != null)
                    suffix = "   [Unavailable]";
            }
            ImGui.pushID(i);
            if (ImGui.selectable(option.caption + suffix, selected)) {
                selectedIndex = i;
                action = option.action;
            }
            if (item != null && ImGui.isItemHovered()) details(item, selectionX, selectionY);
            ImGui.popID();
            if (selected && (changed || previous != i || ImGui.isWindowAppearing())) ImGui.setScrollHereY();
        }
        ImGui.endChild();
        float winX = ImGui.getWindowPosX();
        float winY = ImGui.getWindowPosY();
        boolean menuHovered = ImGui.isMouseHoveringRect(
            winX, winY, winX + ImGui.getWindowWidth(), winY + ImGui.getWindowHeight(), false);
        ImGui.end();
        boolean justOpened = openedThisFrame;
        openedThisFrame = false;
        if (action == null && !matches.isEmpty() && Gdx.input != null && Gdx.input.isKeyJustPressed(Input.Keys.ENTER))
            action = matches.get(selectedIndex).action;
        if (action != null) {
            opened = false;
            action.run();
        } else if (!justOpened && !menuHovered && ImGui.isMouseClicked(ImGuiMouseButton.Left)) {
            opened = false;
        }
    }

    static boolean matchesSearch(String caption, String keywords, String query) {
        String text = (caption + " " + keywords).toLowerCase(Locale.ROOT);
        for (String term : query.strip().toLowerCase(Locale.ROOT).split("\\s+"))
            if (!text.contains(term)) return false;
        return true;
    }
}
