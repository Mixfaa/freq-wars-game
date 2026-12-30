package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

final class AscensionWindow {
    private final SystemsContainer sc;
    private final CloudStorageSystem storage;
    private final ResearchSystem research;
    private final AscensionSystem project;
    private final ImBoolean windowOpen = new ImBoolean(true);

    AscensionWindow(SystemsContainer sc, CloudStorageSystem storage, ResearchSystem research, AscensionSystem project) {
        this.sc = sc;
        this.storage = storage;
        this.research = research;
        this.project = project;
    }

    boolean render(UIRenderingSystem ui) {
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(540, Gdx.graphics.getWidth() - 24),
            Math.min(570, Gdx.graphics.getHeight() - 24));
        boolean close = EscapeKeyInput.consumePress();
        windowOpen.set(true);
        ImGui.begin("Project Ascension", windowOpen, ImGuiWindowFlags.NoCollapse);
        var phase = project.phase();
        ImGui.separatorText("REGIONAL NETWORK    " + project.online() + " / 4");
        ImGui.textWrapped("Select a district to center the map. Build an outpost for 250 scrap and link it directly to the core to double local mining. Wire drills to the outpost to send supplies home.");
        for (var district : District.values()) {
            var engine = sc.mapSystem().getEngine();
            var site = OutpostComponent.find(engine, district);
            String state = site == null ? "Unclaimed" : !OutpostComponent.linked(site) ? "Unlinked"
                : OutpostComponent.online(engine, district) ? "Online" : "Offline";
            if (ImGui.button(district.title + "   " + district.x + ", " + district.y)) {
                if (site == null) ui.focus(district.x, district.y);
                else {
                    var pos = PositionComponent.mapper.get(site);
                    ui.focus(pos.tilePosX(), pos.tilePosY());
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
        return close || !windowOpen.get();
    }
}
