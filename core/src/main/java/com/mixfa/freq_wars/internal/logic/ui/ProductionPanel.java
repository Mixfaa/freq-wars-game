package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.internal.logic.visibility.NetworkEmission;
import imgui.ImGui;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

import java.util.Locale;

final class ProductionPanel {
    enum Overlay {
        OFF("Off", ""),
        POWER("Power", "Grid generation / demand in kW. Red marks unpowered nodes."),
        WORKLOAD("CPU load", "CPU utilization over the last complete second."),
        LOGISTICS("Logistics", "Queued shipments per node. Orange marks pending transfers."),
        LINKS("Links", "Wire count per node. Green shares the core grid. Orange is separate."),
        EMISSION("Emission", "Active signal emission per node. Reaching the network limit triggers a wave.");

        final String label, legend;
        Overlay(String label, String legend) {
            this.label = label;
            this.legend = legend;
        }
    }

    private final SystemsContainer sc;
    private final ImmutableArray<Entity> nodes;
    private final ProductionStats stats;
    private final WorkloadProvider workload;
    private final PowerSystem power;
    private final CloudStorageSystem storage;
    private final Vector3 screen = new Vector3();
    private final ImBoolean windowOpen = new ImBoolean(true);
    private Overlay overlay = Overlay.OFF;

    ProductionPanel(SystemsContainer sc) {
        this.sc = sc;
        var engine = sc.mapSystem().getEngine();
        nodes = engine.getEntitiesFor(Family.all(StructureComponent.class, PositionComponent.class).get());
        stats = engine.getSystem(ProductionStats.class);
        workload = sc.game().getWorkloadProvider();
        power = engine.getSystem(PowerSystem.class);
        storage = engine.getSystem(CloudStorageSystem.class);
    }

    void setOverlay(Overlay mode) { overlay = mode; }

    void cycle() {
        var modes = Overlay.values();
        overlay = modes[(overlay.ordinal() + 1) % modes.length];
    }

    void controls(boolean interactive) {
        if (ImGui.smallButton("[O] Overlays") && interactive) cycle();
    }

    float drawLegend(float x, float y, float width) {
        if (overlay == Overlay.OFF) return 0;
        ImGui.setNextWindowPos(x, y);
        ImGui.setNextWindowSize(width, 0);
        ImGui.begin("###overlayLegend", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize
                | ImGuiWindowFlags.NoInputs | ImGuiWindowFlags.NoFocusOnAppearing | ImGuiWindowFlags.NoSavedSettings);
        ImGui.textColored(105, 225, 215, 255, "Overlay / " + overlay.label);
        ImGui.sameLine();
        ImGui.textDisabled("[O] Cycle");
        ImGui.textWrapped(overlay.legend);
        float height = ImGui.getWindowHeight();
        ImGui.end();
        return height + 6;
    }

    void drawOverlay() {
        if (overlay == Overlay.OFF) return;
        var draw = ImGui.getBackgroundDrawList();
        var core = power.grid(storage.getCloudStorageEntity());
        float tilePixels = GameConstants.TILE_WIDTH * Gdx.graphics.getWidth()
                / (sc.camera().viewportWidth * sc.camera().zoom);
        for (var node : nodes) {
            var pos = PositionComponent.mapper.get(node);
            sc.camera().project(screen.set(pos.x + (pos.width - GameConstants.TILE_WIDTH) / 2, pos.y + (pos.height - GameConstants.TILE_HEIGHT) / 2, 0));
            float x = screen.x, y = Gdx.graphics.getHeight() - screen.y;
            if (x < 0 || y < 0 || x > Gdx.graphics.getWidth() || y > Gdx.graphics.getHeight()) continue;
            var grid = power.grid(node);
            var structure = StructureComponent.mapper.get(node);
            String text;
            int color = 0xff98e778;
            switch (overlay) {
                case WORKLOAD -> {
                    if (structure.type != StructureType.PROCESSOR) continue;
                    int percent = Math.round(workload.loadOf(Flags.extractId(node.flags)) * 100);
                    text = percent + "%";
                    if (percent == 0) color = 0xff59baff;
                }
                case POWER -> {
                    if (grid == null) continue;
                    text = grid.generation + "/" + grid.demand;
                    var unit = ControlUnitComponent.mapper.get(node);
                    if (unit != null && unit.powerLost) color = 0xff6262ff;
                    else if (grid.generation < grid.demand) color = 0xff59baff;
                }
                case LOGISTICS -> {
                    int queued = sc.networkModel().backpressure(node);
                    text = Integer.toString(queued);
                    if (queued > 0) color = 0xff59baff;
                }
                case LINKS -> {
                    text = Integer.toString(structure.structControl.ports().all().size());
                    if (grid == null || grid != core) color = 0xff59baff;
                }
                case EMISSION -> {
                    float emission = NetworkEmission.calculateEmission(node, workload);
                    text = String.format(Locale.ROOT, "%.0f", emission);
                    if (emission >= 25f) color = 0xff6262ff;
                    else if (emission >= 10f) color = 0xff59baff;
                }
                default -> { continue; }
            }
            float width = ImGui.calcTextSizeX(text);
            float scale = Math.min(1, (tilePixels - 5) / width);
            int size = (int) (ImGui.getFontSize() * scale);
            if (size < 10 || tilePixels < 16) {
                draw.addCircleFilled(x, y, Math.min(6, tilePixels * .35f), color);
                continue;
            }
            float w = width * scale / 2, h = size / 2f;
            draw.addRectFilled(x - w - 3, y - h - 2, x + w + 3, y + h + 2, 0xe5201710);
            draw.addText(ImGui.getFont(), size, x - w, y - h, color, text);
        }
    }

    boolean render(UIRenderingSystem ui) {
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(760, Gdx.graphics.getWidth() - 24), Math.min(550, Gdx.graphics.getHeight() - 24));
        windowOpen.set(true);
        ImGui.begin("Production statistics", windowOpen, ImGuiWindowFlags.NoCollapse);
        boolean close = ImGui.button("Close");
        ImGui.sameLine();
        ImGui.textUnformatted("Last " + stats.seconds() + " s   /   " + power.generation + " kW generated   /   "
                + power.demand + " kW requested");
        if (ImGui.beginTabBar("Production tabs")) {
            if (ImGui.beginTabItem("Resources")) {
                resources(stats, storage);
                ImGui.endTabItem();
            }
            if (ImGui.beginTabItem("Processors")) {
                ImGui.textWrapped("Workload over the last complete second. Select a CPU to locate it.");
                ImGui.beginChild("Processors", 0, 0);
                int count = 0;
                for (var node : nodes) {
                    var cpu = ResourceProcessorComponent.mapper.get(node);
                    if (cpu == null) continue;
                    count++;
                    int id = Flags.extractId(node.flags);
                    var pos = PositionComponent.mapper.get(node);
                    var recipe = cpu.resourceConversion();
                    float load = workload.loadOf(id);
                    ImGui.pushID(id);
                    ImGui.progressBar(load, 120, 18, Math.round(load * 100) + "%");
                    ImGui.sameLine();
                    if (ImGui.selectable("CPU (" + pos.tilePosX() + ", " + pos.tilePosY() + ")    "
                            + (recipe == null ? "No recipe" : ProductionTreeTable.label(recipe)), false)) {
                        ui.focus(pos.tilePosX(), pos.tilePosY());
                        close = true;
                    }
                    ImGui.popID();
                }
                if (count == 0) ImGui.textDisabled("Build a CPU to see its workload.");
                ImGui.endChild();
                ImGui.endTabItem();
            }
            ImGui.endTabBar();
        }
        ImGui.end();
        return close || !windowOpen.get() || EscapeKeyInput.consumePress();
    }

    static void resources(ProductionStats stats, CloudStorageSystem storage) {
        ImGui.textWrapped("Mining and processing outputs minus recipe inputs, operating supplies, research, construction and project costs. Transfers are excluded.");
        if (stats.seconds() == 0) ImGui.textDisabled("Waiting for the first simulation second.");
        if (!ImGui.beginTable("Rates", 5, ImGuiTableFlags.RowBg | ImGuiTableFlags.ScrollY)) return;
        ImGui.tableSetupColumn("Resource");
        for (var label : new String[]{"Made/min", "Spent/min", "Net/min", "In core"})
            ImGui.tableSetupColumn(label, ImGuiTableColumnFlags.WidthFixed, 100);
        ImGui.tableSetupScrollFreeze(0, 1);
        ImGui.tableHeadersRow();
        var stock = storage.resourcesUnsafe();
        for (var type : ResourceType.VALUES) {
            double made = stats.madePerMinute(type), spent = stats.spentPerMinute(type);
            ImGui.tableNextColumn();
            ImGui.textWrapped(ProductionTreeTable.label(type));
            ImGui.tableNextColumn();
            ImGui.textUnformatted(String.format(Locale.ROOT, "%.1f", made));
            ImGui.tableNextColumn();
            ImGui.textUnformatted(String.format(Locale.ROOT, "%.1f", spent));
            ImGui.tableNextColumn();
            if (made == spent) ImGui.textDisabled("0");
            else ImGui.textColored(made > spent ? 0xff98e778 : 0xff59baff, String.format(Locale.ROOT, "%+.1f", made - spent));
            ImGui.tableNextColumn();
            ImGui.textUnformatted(Long.toString(stock.getOrDefault(type, 0L)));
        }
        ImGui.endTable();
    }
}
