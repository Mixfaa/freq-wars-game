package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.mixfa.freq_wars.api.enumeration.Technology.*;

public final class TechnologyMenu implements RenderableMenu {
    private static final List<List<Technology>> TIERS = buildTiers();
    private static final Map<Technology, int[]> POSITIONS = indexPositions(TIERS);
    private final ResearchSystem research;
    private final CloudStorageSystem storage;
    private final ImBoolean windowOpen = new ImBoolean(true);
    private Technology selected;

    static List<List<Technology>> buildTiers() {
        var depths = new EnumMap<Technology, Integer>(Technology.class);
        int maxDepth = 0;
        for (var tech : Technology.values()) {
            maxDepth = Math.max(maxDepth, depthOf(tech, depths));
        }
        var tiers = new ArrayList<List<Technology>>(maxDepth + 1);
        for (int i = 0; i <= maxDepth; i++) tiers.add(new ArrayList<>());
        for (var tech : Technology.values()) {
            tiers.get(depths.get(tech)).add(tech);
        }
        return tiers.stream().map(List::copyOf).toList();
    }

    private static int depthOf(Technology tech, Map<Technology, Integer> memo) {
        var cached = memo.get(tech);
        if (cached != null) return cached;
        int depth = 0;
        for (var parent : tech.prerequisites) {
            depth = Math.max(depth, depthOf(parent, memo) + 1);
        }
        memo.put(tech, depth);
        return depth;
    }

    private static Map<Technology, int[]> indexPositions(List<List<Technology>> tiers) {
        var map = new EnumMap<Technology, int[]>(Technology.class);
        for (int col = 0; col < tiers.size(); col++) {
            var column = tiers.get(col);
            for (int row = 0; row < column.size(); row++) {
                map.put(column.get(row), new int[]{col, row});
            }
        }
        return map;
    }

    public TechnologyMenu(ResearchSystem research, CloudStorageSystem storage) {
        this(research, storage, research.active() == null ? ELECTRONICS : research.active());
    }

    public TechnologyMenu(ResearchSystem research, CloudStorageSystem storage, Technology selected) {
        this.research = research;
        this.storage = storage;
        this.selected = selected;
    }

    @Override
    public boolean render() {
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(950, Gdx.graphics.getWidth() - 24), Math.min(585, Gdx.graphics.getHeight() - 24));
        return renderWindow() || EscapeKeyInput.consumePress();
    }

    boolean renderWindow() {
        windowOpen.set(true);
        ImGui.begin("Technology tree", windowOpen, ImGuiWindowFlags.NoCollapse);
        boolean close = ImGui.button("Close");
        ImGui.sameLine();
        ImGui.textUnformatted(research.active() == null ? "Core lab idle"
                : "Researching   " + research.active().title + "   /   15 kW");
        int maxRows = TIERS.stream().mapToInt(List::size).max().orElse(1);
        float branchHeight = Math.max(187, maxRows * 91 + 16);
        ImGui.beginChild("Branches", 0, branchHeight, false, ImGuiWindowFlags.HorizontalScrollbar);
        float startX = ImGui.getCursorScreenPosX(), startY = ImGui.getCursorScreenPosY();
        int columns = Math.max(1, TIERS.size());
        float width = Math.max(175, (ImGui.getContentRegionAvailX() - 36f * (columns - 1)) / columns);
        var draw = ImGui.getWindowDrawList();
        for (int col = 0; col < TIERS.size(); col++) {
            var tier = TIERS.get(col);
            for (int row = 0; row < tier.size(); row++) {
                var tech = tier.get(row);
                float x = startX + col * (width + 36), y = startY + 6 + row * 91;
                for (var parent : tech.prerequisites) {
                    var pos = POSITIONS.get(parent);
                    if (pos == null) continue;
                    int fromCol = pos[0], fromRow = pos[1];
                    float px = startX + fromCol * (width + 36) + width;
                    float py = startY + 33 + fromRow * 91;
                    int color = research.unlocked(parent) ? 0xff91dc66 : 0xff736357;
                    if (fromCol == col - 1) draw.addLine(px, py, x, y + 27, color, 2);
                    else {
                        float laneY = startY + 78 + Math.min(fromRow, row) * 91;
                        draw.addLine(px, py, px + 12, laneY, color, 2);
                        draw.addLine(px + 12, laneY, x - 12, laneY, color, 2);
                        draw.addLine(x - 12, laneY, x, y + 27, color, 2);
                    }
                }
                String state = research.unlocked(tech) ? "Complete" : !research.available(tech) ? "Locked"
                        : (research.active() == tech ? "Active   " : "") + research.seconds(tech) + " / " + tech.seconds + " s";
                ImGui.setCursorScreenPos(x, y);
                ImGui.pushStyleColor(imgui.flag.ImGuiCol.Button, selected == tech ? 0xffa9622d
                        : research.unlocked(tech) ? 0xff514c1f : research.available(tech) ? 0xff62452b : 0xff393334);
                if (ImGui.button(tech.title + "\n" + state + "###" + tech.name(), width, 54)) selected = tech;
                ImGui.popStyleColor();
            }
        }
        ImGui.endChild();
        ImGui.separatorText(selected.title);
        ImGui.textWrapped("Unlocks   " + selected.unlocks);
        var parents = selected.prerequisites;
        for (var parent : parents) {
            if (ImGui.smallButton((research.unlocked(parent) ? "Done   " : "Requires   ") + parent.title)) selected = parent;
            ImGui.sameLine();
        }
        if (!parents.isEmpty()) ImGui.newLine();
        ImGui.progressBar((float) research.seconds(selected) / selected.seconds, -1, 18,
                research.seconds(selected) + " / " + selected.seconds + " s");
        if (!research.unlocked(selected)) {
            ImGui.textWrapped("Supply the core every second. Missing materials pause progress. Switching topics keeps completed seconds.");
            for (var resource : ResourceType.VALUES) {
                var cost = selected.costPerSecond.get(resource);
                if (cost == null) continue;
                long stock = storage.resourcesUnsafe().getOrDefault(resource, 0L);
                ImGui.textColored(stock >= cost ? 120 : 255, stock >= cost ? 220 : 155, 135, 255,
                        ProductionTreeTable.label(resource) + "   " + cost + "/s    " + stock + " stored    "
                                + (selected.seconds - research.seconds(selected)) * cost + " remaining");
            }
            ImGui.beginDisabled(!research.available(selected));
            if (research.active() == selected) {
                if (ImGui.button("Pause research")) research.select(null);
            } else if (ImGui.button("Start research")) research.select(selected);
            ImGui.endDisabled();
        }
        ImGui.end();
        return close || !windowOpen.get();
    }
}
