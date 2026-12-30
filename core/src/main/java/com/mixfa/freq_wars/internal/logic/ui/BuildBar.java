package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.player.component.PlayerComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiHoveredFlags;
import imgui.flag.ImGuiWindowFlags;

import java.util.Map;
import java.util.stream.Collectors;

final class BuildBar {
    private static final StructureDefinition[] SHORTCUTS = {
        StructureDefinition.DRILL, StructureDefinition.CPU, StructureDefinition.ROUTER, StructureDefinition.RELAY,
        StructureDefinition.JAMMER, StructureDefinition.REPAIR, StructureDefinition.RADAR
    };

    private final SystemsContainer sc;
    private final CloudStorageSystem storage;
    private final PlayerSystem playerSystem;

    BuildBar(SystemsContainer sc, CloudStorageSystem storage) {
        this.sc = sc;
        this.storage = storage;
        this.playerSystem = sc.mapSystem().getEngine().getSystem(PlayerSystem.class);
    }

    private static String compactCost(StructureDefinition item) {
        if (item.price == null) return "";
        return item.price.getCosts().entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> ResourceIcons.icon(e.getKey()) + " " + e.getValue())
            .collect(Collectors.joining(" "));
    }

    void render(CommandPaletteMenu palette, int selectionX, int selectionY, boolean ranges, boolean interactive) {
        ImGui.setNextWindowPos(Gdx.graphics.getWidth() * .5f, Gdx.graphics.getHeight() - 10, 0, .5f, 1);
        ImGui.begin("###construction", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);
        ImGui.textColored(255, 192, 90, 255,
            ResourceIcons.icon(ResourceType.HARDWARE_SCRAP) + " SCRAP  "
                + storage.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L));
        if (playerSystem != null && playerSystem.getPlayer() != null) {
            var hp = HealthComponent.mapper.get(playerSystem.getPlayer());
            var pc = PlayerComponent.mapper.get(playerSystem.getPlayer());
            if (hp != null && pc != null) {
                ImGui.sameLine();
                boolean lowHp = hp.health < hp.maxHealth * 0.35f;
                ImGui.textColored(lowHp ? 255 : 130, lowHp ? 115 : 225, lowHp ? 105 : 165, 255,
                    "HP " + Math.round(hp.health) + "/" + Math.round(hp.maxHealth));
                ImGui.sameLine();
                ImGui.pushStyleColor(ImGuiCol.Text, 115, 200, 255, 255);
                ImGui.textUnformatted("Dash " + Math.round(pc.energy) + "%");
                ImGui.popStyleColor();
            }
        }
        if (Gdx.graphics.getWidth() >= 760) ImGui.sameLine();
        if (ImGui.button("Build [B]") && interactive) palette.open(selectionX, selectionY, true);
        ImGui.sameLine();
        boolean shiftHeld = interactive && (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT));
        if (shiftHeld) {
            ImGui.textColored(120, 225, 165, 255, "WIRING MODE: click a structure to link/unlink");
        } else {
            ImGui.textUnformatted("RMB/X Actions   Shift+click Wire");
        }
        if (Gdx.graphics.getWidth() >= 560) ImGui.sameLine();
        ImGui.textUnformatted("Home Core   R Ranges " + (ranges ? "on" : "off"));
        for (int i = 0; i < SHORTCUTS.length; i++) {
            var build = SHORTCUTS[i];
            String label = (i + 1) + " " + build.icon + " " + build.label + "  " + compactCost(build);
            if (i != 0 && ImGui.getItemRectMaxX() - ImGui.getWindowPosX() + ImGui.calcTextSizeX(label) + 42 < Gdx.graphics.getWidth())
                ImGui.sameLine();
            String reason = build.buildError(sc.mapSystem(), storage, selectionX, selectionY);
            ImGui.beginDisabled(!interactive || reason != null);
            boolean clicked = ImGui.button(label);
            ImGui.endDisabled();
            if (ImGui.isItemHovered(ImGuiHoveredFlags.AllowWhenDisabled))
                palette.details(build, selectionX, selectionY);
            if (interactive && (clicked || Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)))
                palette.construct(build, selectionX, selectionY);
        }
        ImGui.end();
    }
}
