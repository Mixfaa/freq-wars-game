package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.objectives.Objective;
import com.mixfa.freq_wars.internal.logic.objectives.ObjectiveWorld;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.*;
import imgui.ImGui;

import java.util.List;

final class OpeningGuide {
    private final SystemsContainer sc;
    private final List<Objective> objectives;
    private final ObjectiveWorld world;
    private final CloudStorageSystem storage;
    private boolean expanded = true;
    private int manualIndex = -1;

    OpeningGuide(SystemsContainer sc, Objective objective) {
        this(sc, List.of(objective));
    }

    OpeningGuide(SystemsContainer sc, List<Objective> objectives) {
        this.sc = sc;
        this.objectives = List.copyOf(objectives);
        var engine = sc.mapSystem().getEngine();
        world = new ObjectiveWorld(engine);
        storage = engine.getSystem(CloudStorageSystem.class);
    }

    private boolean step(boolean done, String text) {
        if (done) ImGui.pushStyleColor(imgui.flag.ImGuiCol.Text, 0xffa8dc78);
        boolean clicked = ImGui.selectable((done ? "[+] " : "[ ] ") + text, false);
        if (done) ImGui.popStyleColor();
        return clicked;
    }

    private void focus(UIRenderingSystem ui, Entity node) {
        var pos = PositionComponent.mapper.get(node);
        ui.focus(pos.tilePosX(), pos.tilePosY());
    }

    private void findDeposit(UIRenderingSystem ui, ResourceType resource) {
        var world = sc.mapSystem().getWorldMap();
        int cx = GameConstants.WORLD_WIDTH / 2, cy = GameConstants.WORLD_HEIGHT / 2;
        int best = Integer.MAX_VALUE, tx = 0, ty = 0;
        for (int x = 0; x < world.length; x++) {
            for (int y = 0; y < world[x].length; y++) {
                int distance = Math.abs(x - cx) + Math.abs(y - cy);
                if (distance < best && world[x][y] instanceof WorldMapTile.OreDeposit ore
                        && ore.oreType == resource && ore.canPlaceStructure()) {
                    best = distance;
                    tx = x;
                    ty = y;
                }
            }
        }
        if (best < Integer.MAX_VALUE) ui.focus(tx, ty);
    }

    private RenderableMenu navigate(UIRenderingSystem ui, Objective.Destination destination) {
        switch (destination) {
            case Objective.Focus target -> focus(ui, target.node());
            case Objective.Deposit target -> findDeposit(ui, target.resource());
            case Objective.Recipes target -> { return new ProductionTreeTable(target.resource()); }
            case Objective.Topic target -> { return new TechnologyMenu(world.research, storage, target.technology()); }
            case Objective.Build target -> ui.chooseBuild(target.definition());
        }
        return null;
    }

    private int activeIndex() {
        if (manualIndex >= 0 && manualIndex < objectives.size()) return manualIndex;
        for (int i = 0; i < objectives.size(); i++) {
            if (!objectives.get(i).evaluate(world).complete()) return i;
        }
        return objectives.size() - 1;
    }

    RenderableMenu render(UIRenderingSystem ui, boolean interactive) {
        if (objectives.isEmpty()) return null;
        int index = activeIndex();
        var objective = objectives.get(index);
        String counter = objectives.size() > 1 ? " (" + (index + 1) + "/" + objectives.size() + ")" : "";
        if (ImGui.smallButton((expanded ? "- " : "+ ") + objective.title() + counter) && interactive)
            expanded = !expanded;
        if (objectives.size() > 1) {
            ImGui.sameLine();
            ImGui.beginDisabled(!interactive || index == 0);
            if (ImGui.smallButton("<")) manualIndex = index - 1;
            ImGui.endDisabled();
            ImGui.sameLine();
            ImGui.beginDisabled(!interactive || index == objectives.size() - 1);
            if (ImGui.smallButton(">")) manualIndex = index + 1;
            ImGui.endDisabled();
        }
        if (!expanded) return null;
        var status = objective.evaluate(world);
        if (!status.complete()) {
            for (var progress : status.steps())
                if (step(progress.done(), progress.label()) && interactive)
                    return navigate(ui, progress.destination());
        }
        ImGui.textWrapped(status.hint());
        if (status.complete() && index + 1 < objectives.size()) {
            if (ImGui.smallButton("Next: " + objectives.get(index + 1).title()) && interactive)
                manualIndex = index + 1;
        } else if (status.complete() && objective.next() != null) {
            String label = objective.next() instanceof Objective.Topic topic ? "Explore " + topic.technology().title : "Next";
            if (ImGui.smallButton(label) && interactive) return navigate(ui, objective.next());
        }
        return null;
    }
}
