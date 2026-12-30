package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.utils.Utils;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

import java.util.List;

public class UpgradeStructureMenu implements RenderableMenu {
    private record UpgradeOption(String label, StructurePrice price) {}

    private final List<UpgradeOption> options;
    private int selectedIndex = 0;
    private final int x;
    private final int y;
    private final Game game;
    private final ImBoolean windowOpen = new ImBoolean(true);

    public UpgradeStructureMenu(Game game, int x, int y) {
        this.game = game;
        this.x = x;
        this.y = y;
        this.options = List.of(
            new UpgradeOption("Network throughput", StructurePrice.STRUCTURE_UPDATE),
            new UpgradeOption("Miner level", StructurePrice.MINER_UPGRADE),
            new UpgradeOption("Processor level", StructurePrice.PROCESSOR_UPGRADE)
        );
    }

    public UpgradeStructureMenu(SystemsContainer sc, int x, int y) {
        this.game = sc.game();
        this.x = x;
        this.y = y;
        var entity = sc.mapSystem().findEntity(x, y);
        var available = sc.structureUpdateSystem().availableUpgrades(entity);
        this.options = available.stream()
            .map(u -> new UpgradeOption(labelFor(u.price()), u.price()))
            .toList();
    }

    private static String labelFor(StructurePrice price) {
        return switch (price) {
            case STRUCTURE_UPDATE -> "Network throughput";
            case MINER_UPGRADE -> "Miner level";
            case PROCESSOR_UPGRADE -> "Processor level";
            default -> Utils.formatEnumName(price);
        };
    }

    @Override
    public boolean render() {
        if (options.isEmpty()) return true;
        selectedIndex = UiUtils.handleContextMenuKeys(selectedIndex, options.size());
        if (selectedIndex == -1) return true;

        UiUtils.setNextWindowPosCenter();
        windowOpen.set(true);
        ImGui.begin("Select upgrade", windowOpen, ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoCollapse);

        for (int i = 0; i < options.size(); i++) {
            var option = options.get(i);
            if (ImGui.selectable(option.label(), i == selectedIndex)) selectedIndex = i;
        }

        var selected = options.get(selectedIndex);
        ImGui.separator();
        ImGui.textUnformatted(ProductionTreeTable.amounts(selected.price().getCosts()));
        boolean confirm = ImGui.button("Upgrade") || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        ImGui.sameLine();
        boolean cancel = ImGui.button("Cancel");
        ImGui.end();

        if (cancel || !windowOpen.get()) return true;
        if (confirm) {
            game.upgradeStructure(x, y, selected.price());
            return true;
        }

        return false;
    }
}
