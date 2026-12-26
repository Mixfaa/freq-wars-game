package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import static com.mixfa.freq_wars.api.enumeration.Technology.*;

public final class TechnologyMenu implements RenderableMenu {
    private static final Technology[][] TIERS = {
            {ELECTRONICS, SOLAR}, {LOGIC, STORAGE}, {AUTOMATION, QUANTUM}, {ASCENSION, FUSION}
    };
    private final ResearchSystem research;
    private final CloudStorageSystem storage;
    private Technology selected;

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
        ImGui.begin("Technology tree", ImGuiWindowFlags.NoCollapse);
        boolean close = ImGui.button("Close");
        ImGui.sameLine();
        ImGui.textUnformatted(research.active() == null ? "Core lab idle"
                : "Researching   " + research.active().title + "   /   15 kW");
        ImGui.beginChild("Branches", 0, 187, false, ImGuiWindowFlags.HorizontalScrollbar);
        float startX = ImGui.getCursorScreenPosX(), startY = ImGui.getCursorScreenPosY();
        float width = Math.max(175, (ImGui.getContentRegionAvailX() - 108) / 4);
        var draw = ImGui.getWindowDrawList();
        for (int col = 0; col < TIERS.length; col++) {
            for (int row = 0; row < 2; row++) {
                var tech = TIERS[col][row];
                float x = startX + col * (width + 36), y = startY + 6 + row * 91;
                for (var parent : tech.prerequisites) {
                    int from = col - 1;
                    while (TIERS[from][0] != parent && TIERS[from][1] != parent) from--;
                    float px = startX + from * (width + 36) + width;
                    float py = startY + 33 + (TIERS[from][0] == parent ? 0 : 91);
                    int color = research.unlocked(parent) ? 0xff91dc66 : 0xff736357;
                    if (from == col - 1) draw.addLine(px, py, x, y + 27, color, 2);
                    else {
                        draw.addLine(px, py, px + 12, startY + 78, color, 2);
                        draw.addLine(px + 12, startY + 78, x - 12, startY + 78, color, 2);
                        draw.addLine(x - 12, startY + 78, x, y + 27, color, 2);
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
        return close;
    }
}
