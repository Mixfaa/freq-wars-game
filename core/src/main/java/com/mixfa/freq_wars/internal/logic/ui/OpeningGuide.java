package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.objectives.Objective;
import com.mixfa.freq_wars.internal.logic.objectives.ObjectiveWorld;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.*;
import imgui.ImGui;

final class OpeningGuide {
    private final SystemsContainer sc;
    private final Objective objective;
    private final ObjectiveWorld world;
    private final CloudStorageSystem storage;
    private boolean expanded = true;

    OpeningGuide(SystemsContainer sc, Objective objective) {
        this.sc = sc;
        this.objective = objective;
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

    RenderableMenu render(UIRenderingSystem ui, boolean interactive) {
        if (ImGui.smallButton((expanded ? "- " : "+ ") + objective.title()) && interactive)
            expanded = !expanded;
        if (!expanded) return null;
        var status = objective.evaluate(world);
        if (!status.complete()) {
            for (var progress : status.steps())
                if (step(progress.done(), progress.label()) && interactive)
                    return navigate(ui, progress.destination());
        }
        ImGui.textWrapped(status.hint());
        if (status.complete() && objective.next() != null) {
            String label = objective.next() instanceof Objective.Topic topic ? "Explore " + topic.technology().title : "Next";
            if (ImGui.smallButton(label) && interactive) return navigate(ui, objective.next());
        }
        return null;
    }
}
