package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public final class PowerMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final int x, y;
    private final ImBoolean windowOpen = new ImBoolean(true);
    private TechnologyMenu topic;

    public PowerMenu(SystemsContainer sc, int x, int y) {
        this.sc = sc;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean render() {
        if (topic != null) {
            if (topic.render()) topic = null;
            return false;
        }
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(600, Gdx.graphics.getWidth() - 24), Math.min(570, Gdx.graphics.getHeight() - 24));
        var engine = sc.mapSystem().getEngine();
        var power = engine.getSystem(PowerSystem.class);
        var storage = engine.getSystem(CloudStorageSystem.class);
        var research = engine.getSystem(ResearchSystem.class);
        windowOpen.set(true);
        ImGui.begin("Electricity", windowOpen, ImGuiWindowFlags.NoCollapse);
        boolean close = ImGui.button("Close");
        ImGui.sameLine();
        ImGui.textUnformatted(power.gridCount + " grids    " + power.generation + " kW generated    "
                + power.demand + " kW requested");
        ImGui.textWrapped("Wire machines together with Shift-click. Each connected network shares power. The core provides " + StructureDefinition.CORE.ratedGeneration() + " kW. Research, defenses and outposts take priority over production.");
        ImGui.textWrapped("Generators and batteries carry power only. Keep the direct links that route your resources.");
        ImGui.textWrapped("Hover a building in the construction menu to see its power use. Disable idle machines to free capacity.");
        ImGui.separatorText("Build at " + x + ", " + y);
        boolean free = sc.mapSystem().canDeployOnTile(x, y);
        if (!free) ImGui.textWrapped("Select a free tile before opening this panel.");
        StructureType build = null;
        for (var item : StructureDefinition.BUILDABLE) {
            var tech = item.research;
            if (!item.powerEquipment()) continue;
            var type = item.structure;
            var price = item.price;
            ImGui.separator();
            ImGui.textWrapped(item.icon + " " + item.label + "   /   " + item.description);
            ImGui.textWrapped(ProductionTreeTable.amounts(price.getCosts()));
            boolean unlocked = research.unlocked(tech);
            boolean enough = storage.hasEnoughResources(price);
            ImGui.beginDisabled(!free || !enough || !unlocked);
            if (ImGui.button("Build " + ProductionTreeTable.label(type))) build = type;
            ImGui.endDisabled();
            ImGui.sameLine();
            if (!unlocked) {
                if (ImGui.smallButton("Research " + tech.title)) topic = new TechnologyMenu(research, storage, tech);
            }
            else if (!enough) ImGui.textUnformatted("Insufficient core stock");
        }
        ImGui.end();
        if (build != null) sc.game().deployPower(x, y, build);
        return close || !windowOpen.get() || build != null || EscapeKeyInput.consumePress();
    }
}
