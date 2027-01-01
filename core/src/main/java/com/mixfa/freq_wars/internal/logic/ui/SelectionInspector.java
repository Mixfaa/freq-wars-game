package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerSystem;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.InventoryMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.PowerMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.SetProcessorConversionMenu;
import com.mixfa.freq_wars.internal.logic.visibility.NetworkEmission;
import imgui.ImGui;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiWindowFlags;

import java.util.Locale;
import java.util.Map;

final class SelectionInspector {
    private final SystemsContainer sc;
    private final CloudStorageSystem storage;
    private final PowerSystem power;
    private final ResearchSystem research;
    private final AscensionSystem project;
    private final EnemySystem enemies;
    private final CommandPaletteMenu palette;
    private final ObjectLongHashMap<ResourceType> minerDepositTable = new ObjectLongHashMap<>();
    private final NetworkEditManipulationMenu.ConfigureButton configureButton = new NetworkEditManipulationMenu.ConfigureButton();

    SelectionInspector(SystemsContainer sc, CloudStorageSystem storage, PowerSystem power,
                       ResearchSystem research, AscensionSystem project, EnemySystem enemies,
                       CommandPaletteMenu palette) {
        this.sc = sc;
        this.storage = storage;
        this.power = power;
        this.research = research;
        this.project = project;
        this.enemies = enemies;
        this.palette = palette;
    }

    void render(WorldMapTile tile, int selectionX, int selectionY, boolean interactive) {
        var entity = tile instanceof WorldMapTile.EntityContainer container ? container.entity() : null;
        var structure = entity == null ? null : StructureComponent.mapper.get(entity);
        ImGui.separator();
        String position = "(" + selectionX + ", " + selectionY + ")";
        if (structure != null) {
            var pos = PositionComponent.mapper.get(entity);
            String type = structure.type == StructureType.MINER && pos != null && pos.width > GameConstants.TILE_WIDTH
                ? StructureDefinition.BIG.icon + " Big miner" : ProductionTreeTable.label(structure.type);
            ImGui.textColored(255, 192, 90, 255, type + "   " + position);
        } else ImGui.textUnformatted("Tile   " + position);
        if (entity != null) {
            var name = NameComponent.mapper.get(entity);
            if (name != null) {
                ImGui.pushTextWrapPos(0);
                ImGui.textUnformatted(name.name);
                ImGui.popTextWrapPos();
            }
            var health = HealthComponent.mapper.get(entity);
            if (health != null) {
                ImGui.progressBar(health.health / health.maxHealth, -1, 18,
                    "Health   " + Math.round(health.health) + " / " + Math.round(health.maxHealth));
                if (!health.isWorking()) ImGui.textColored(255, 145, 90, 255, "Broken - repair required");
                long repairCost = sc.structureUpdateSystem().repairCost(entity);
                if (repairCost > 0) {
                    long scrap = storage.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L);
                    boolean canAfford = scrap >= repairCost;
                    ImGui.beginDisabled(!interactive || !canAfford);
                    if (ImGui.button("Repair (" + repairCost + " Hardware scrap)")) {
                        try {
                            sc.structureUpdateSystem().repairStructure(entity);
                        } catch (GameException e) {
                            sc.errorDisplay().displayError(e, entity);
                        }
                    }
                    ImGui.endDisabled();
                    if (ImGui.isItemHovered(imgui.flag.ImGuiHoveredFlags.AllowWhenDisabled)) {
                        ImGui.setTooltip("Restore full health using Hardware scrap from Evil.\n"
                            + "Hardware scrap   " + scrap + " / " + repairCost);
                    }
                }
            }
            var unit = ControlUnitComponent.mapper.get(entity);
            if (unit != null && !unit.isEnabledData.value)
                ImGui.textColored(255, 145, 90, 255, "Node disabled");
            else if (unit != null && unit.powerLost)
                ImGui.textColored(255, 145, 90, 255, "No power - connect a source");
        }

        if (!ImGui.beginTabBar(structure == null ? "Tile details" : "Structure details")) return;
        if (structure != null) {
            if (beginPanelTab("Overview")) {
                overview(entity, structure, selectionX, selectionY, interactive);
                endPanelTab();
            }
            if (beginPanelTab("Stock")) {
                stockPanel(entity, structure, selectionX, selectionY, interactive);
                endPanelTab();
            }
        }
        if (entity != null && beginPanelTab("Log")) {
            UiUtils.renderLog(entity, interactive);
            endPanelTab();
        }
        if (beginPanelTab("Sector")) {
            sector(tile, selectionX, selectionY, interactive);
            endPanelTab();
        }
        if (beginPanelTab("Base")) {
            basePanel(selectionX, selectionY, interactive);
            endPanelTab();
        }
        ImGui.endTabBar();
    }

    // Keep the selection and tabs visible while the active page scrolls.
    private static boolean beginPanelTab(String title) {
        if (!ImGui.beginTabItem(title)) return false;
        float available = ImGui.getIO().getDisplaySizeY() - 160 - ImGui.getCursorPosY() - ImGui.getStyle().getWindowPaddingY();
        ImGui.setNextWindowSizeConstraints(0, 0, Float.MAX_VALUE, Math.max(80, available));
        ImGui.beginChild("Details", 0, 0, ImGuiChildFlags.AutoResizeY);
        return true;
    }

    private static void endPanelTab() {
        ImGui.endChild();
        ImGui.endTabItem();
    }

    private void stockPanel(Entity entity, StructureComponent structure, int selectionX, int selectionY, boolean interactive) {
        long used = structure.inventoryLimit - structure.structControl.freeInventorySpace();
        ImGui.progressBar((float) used / structure.inventoryLimit, -1, 18,
            "Used   " + used + " / " + structure.inventoryLimit);
        if (ImGui.button("Transfer resources [I]") && interactive)
            palette.showMenu(new InventoryMenu(sc, selectionX, selectionY));
        ImGui.sameLine();
        ImGui.beginDisabled(used <= 0 || !interactive);
        if (UiUtils.dangerButton("Clear")) ImGui.openPopup("ConfirmClearStock");
        ImGui.endDisabled();
        if (ImGui.beginPopupModal("ConfirmClearStock", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.textWrapped("Delete all resources from " + StructureIcons.name(structure.structControl) + "?");
            if (UiUtils.dangerButton("Delete all")) {
                sc.structureSystem().clearResources(entity);
                ImGui.closeCurrentPopup();
            }
            ImGui.sameLine();
            if (ImGui.button("Cancel") || EscapeKeyInput.consumePress()) ImGui.closeCurrentPopup();
            ImGui.endPopup();
        }
        if (used == 0) ImGui.textDisabled("No resources stored");
        for (var type : ResourceType.VALUES) {
            long amount = structure.resources.getOrDefault(type, 0L);
            if (amount == 0) continue;
            String value = Long.toString(amount);
            float offset = ImGui.getContentRegionAvailX() - ImGui.calcTextSizeX(value);
            resourceLink(type, interactive);
            if (offset > ImGui.calcTextSizeX(ProductionTreeTable.label(type)) + 8)
                ImGui.sameLine(offset);
            ImGui.textUnformatted(value);
        }
    }

    private void overview(Entity entity, StructureComponent structure, int selectionX, int selectionY, boolean interactive) {
        var processor = ResourceProcessorComponent.mapper.get(entity);
        if (processor != null) {
            var recipe = processor.resourceConversion();
            ImGui.separatorText("Processing");
            ImGui.textWrapped("Module   " + ProductionTreeTable.label(processor.processingModule));
            ImGui.textWrapped("Recipe   " + (recipe == null ? "None" : ProductionTreeTable.label(recipe)));
            if (ImGui.button("Choose recipe") && interactive)
                palette.showMenu(new SetProcessorConversionMenu(selectionX, selectionY, sc));
            if (recipe != null) {
                int ticks = processor.timer.tickDuration();
                cycleStatus(processor.resourceProcessingUnit.isWorking(), ticks);
                inputs(processor.conversionInputs, structure, ticks, interactive);
                ImGui.separatorText("Outputs");
                for (var type : ResourceType.VALUES) {
                    long amount = processor.conversionOutputs.getOrDefault(type, 0L);
                    if (amount > 0) output(type, amount, ticks, interactive);
                }
            }
        }
        var consumer = ResourceConsumerComponent.mapper.get(entity);
        if (consumer != null) {
            ImGui.separatorText("Operating supplies");
            int ticks = consumer.clock.tickDuration();
            cycleStatus(consumer.isWorking, ticks);
            inputs(consumer.resources, structure, ticks, interactive);
        }
        var miner = MinerComponent.mapper.get(entity);
        if (miner != null) {
            ImGui.separatorText("Mining output");
            minerDepositTable.clear();
            miner.production(sc.mapSystem().getEngine(), entity, minerDepositTable);
            for (var type : ResourceType.VALUES) {
                long amount = minerDepositTable.get(type);
                if (amount > 0) output(type, amount, miner.timer.tickDuration(), interactive);
            }
        }
        ImGui.separatorText("Network");
        var ports = structure.structControl.ports();
        ImGui.textUnformatted("Connections    " + ports.all().size()
            + " (" + ports.outputs().size() + " out / " + ports.inputs().size() + " in)");
        ImGui.textUnformatted("Backpressure   " + sc.networkModel().backpressure(entity));
        float nodeEmission = NetworkEmission.calculateEmission(entity, sc.game().getWorkloadProvider());
        ImGui.textUnformatted(String.format(Locale.ROOT, "Emission       %.1f / %.0f",
            nodeEmission, structure.type.baseEmission));
        var settings = configureButton.render(sc, entity, "Configure node",
            interactive && !palette.isOpened(), palette.activeMenu());
        if (settings != null) palette.showMenu(settings);
        var grid = power.grid(entity);
        if (grid != null) {
            ImGui.separatorText("Local grid");
            ImGui.textUnformatted("Generation     " + grid.generation + " kW");
            ImGui.textUnformatted("Load           " + grid.demand + " kW");
            if (grid.capacity > 0)
                ImGui.progressBar((float) grid.stored / grid.capacity, -1, 18,
                    "Stored   " + grid.stored / GameConstants.TICKS_PER_SECOND + " kJ");
        }
    }

    private static void cycleStatus(boolean running, int ticks) {
        ImGui.textUnformatted((running ? "Running" : "Idle") + "   " +
            ticks / (float) GameConstants.TICKS_PER_SECOND + " s per cycle");
    }

    private void resourceLink(ResourceType type, boolean interactive) {
        if (ImGui.selectable(ProductionTreeTable.label(type)) && interactive)
            palette.showMenu(new ProductionTreeTable(type));
        if (ImGui.isItemHovered()) ImGui.setTooltip(type.getDescription() + "\nExplore sources and uses");
    }

    private static String rate(long amount, int ticks) {
        return Math.round(amount * 100.0 * GameConstants.TICKS_PER_SECOND / ticks) / 100.0 + "/s";
    }

    private void inputs(Map<ResourceType, Long> inputs, StructureComponent structure, int ticks, boolean interactive) {
        ImGui.separatorText("Inputs   Stock / needed");
        ImGui.pushID("Inputs");
        for (var type : ResourceType.VALUES) {
            long needed = inputs.getOrDefault(type, 0L);
            if (needed == 0) continue;
            long stock = structure.resources.getOrDefault(type, 0L);
            resourceLink(type, interactive);
            String amounts = stock + " / " + needed + "   " + rate(needed, ticks);
            ImGui.pushTextWrapPos(0);
            if (stock < needed)
                ImGui.textColored(255, 155, 105, 255, amounts + "   Short " + (needed - stock));
            else ImGui.textColored(120, 220, 170, 255, amounts + "   Ready");
            ImGui.popTextWrapPos();
        }
        ImGui.popID();
    }

    private void output(ResourceType type, long amount, int ticks, boolean interactive) {
        resourceLink(type, interactive);
        ImGui.textUnformatted("   " + amount + " per cycle   " + rate(amount, ticks));
    }

    private void basePanel(int selectionX, int selectionY, boolean interactive) {
        if (ImGui.button("Power") && interactive)
            palette.showMenu(new PowerMenu(sc, selectionX, selectionY));
        int damagedCount = sc.structureUpdateSystem().damagedStructureCount();
        if (damagedCount > 0) {
            long totalCost = sc.structureUpdateSystem().totalRepairCost();
            long scrap = storage.resourcesUnsafe().getOrDefault(ResourceType.HARDWARE_SCRAP, 0L);
            ImGui.sameLine();
            ImGui.beginDisabled(!interactive || scrap < totalCost);
            if (ImGui.button("Repair all (" + damagedCount + ", " + totalCost + " scrap)")) {
                try {
                    sc.structureUpdateSystem().repairAllStructures();
                } catch (GameException e) {
                    sc.errorDisplay().displayError(e);
                }
            }
            ImGui.endDisabled();
            if (ImGui.isItemHovered(imgui.flag.ImGuiHoveredFlags.AllowWhenDisabled)) {
                ImGui.setTooltip("Repair all " + damagedCount + " damaged structures using Hardware scrap from Evil.\n"
                    + "Hardware scrap   " + scrap + " / " + totalCost);
            }
        }
        ImGui.separatorText("Research");
        if (research.active() != null) {
            var topic = research.active();
            ImGui.textWrapped(topic.title);
            ImGui.progressBar((float) research.seconds(topic) / topic.seconds, -1, 18,
                research.seconds(topic) + " / " + topic.seconds + " s");
            if (topic.costPerSecond.entrySet().stream().anyMatch(e -> storage.resourcesUnsafe().getOrDefault(e.getKey(), 0L) < e.getValue()))
                ImGui.textColored(255, 165, 90, 255, "Research awaiting supplies");
        } else ImGui.textDisabled("No active research");
        ImGui.separatorText("Power");
        ImGui.textWrapped((power.day() ? "Day" : "Night") + "  " + power.secondsLeft() + " s    "
            + power.generation + " / " + power.demand + " kW supply / load");
        ImGui.separatorText("Project");
        ImGui.textWrapped(!research.unlocked(Technology.ASCENSION) && project.phase() == Phase.FRAME
            ? "Requires Collective intelligence" : project.phase() == Phase.DEFENSE
            ? "Upload   " + project.seconds() + " / " + AscensionSystem.DEFENSE_SECONDS + " s"
            : project.phase().title);
        ImGui.separatorText("Network");
        ImGui.textUnformatted("Total backpressure   " + sc.networkModel().totalBackpressure());
        if (enemies != null) {
            ImGui.separatorText("Emission");
            float current = enemies.currentEmission();
            float limit = enemies.emissionLimit();
            ImGui.progressBar(Math.clamp(current / limit, 0f, 1f), -1, 18,
                Math.round(current) + " / " + Math.round(limit));
            ImGui.textUnformatted("Waves triggered   " + enemies.waveNumber()
                + "   (+" + Math.round(enemies.emissionLimitStep()) + " per wave)");
            if (enemies.waveActive())
                ImGui.textColored(255, 130, 90, 255, "Wave " + enemies.waveNumber()
                    + " active (" + enemies.pendingBursts() + " bursts left)");
        }
    }

    private void sector(WorldMapTile tile, int selectX, int selectY, boolean interactive) {
        var district = District.at(selectX, selectY);
        if (district != null) {
            var outpost = OutpostComponent.find(sc.mapSystem().getEngine(), district);
            ImGui.textWrapped(district.title + " / " + ProductionTreeTable.label(district.ore));
            if (outpost != null && !OutpostComponent.linked(outpost)) {
                if (ImGui.button(StructureIcons.icon(StructureType.OUTPOST) + " Link outpost to core") && interactive) {
                    try {
                        palette.linkOutpost(outpost);
                    } catch (GameException e) {
                        sc.errorDisplay().displayError(e, outpost);
                    }
                }
            } else if (outpost != null)
                ImGui.textUnformatted(OutpostComponent.online(sc.mapSystem().getEngine(), district)
                    ? "Outpost online   2x yield" : "Outpost offline");
            else if (ImGui.button(StructureIcons.icon(StructureType.OUTPOST) + " Outpost / 250 scrap") && interactive) {
                try {
                    sc.game().deployOutpost(selectX, selectY);
                } catch (GameException e) {
                    sc.errorDisplay().displayError(e, StructureDefinition.OUTPOST.label, selectX, selectY);
                }
            }
        }
        ImGui.separatorText("Terrain");
        switch (tile) {
            case WorldMapTile.EmptyTile _ -> ImGui.text("Foundry floor");
            case WorldMapTile.EnemySpawner _ -> ImGui.text("Enemy spawner");
            case WorldMapTile.Obstacle _ -> ImGui.text("Obstacle");
            case WorldMapTile.OreDeposit oreDeposit -> {
                ImGui.text("Ore deposit");
                resourceLink(oreDeposit.oreType, interactive);
                ImGui.text("Multiplier:");
                ImGui.sameLine();
                ImGui.text(Float.toString(Math.round(oreDeposit.amountSpeedMultiplier * 100) / 100f));
            }
        }
    }
}
