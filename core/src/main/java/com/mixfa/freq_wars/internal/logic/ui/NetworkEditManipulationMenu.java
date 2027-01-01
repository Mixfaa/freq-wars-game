package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ConversionPicker;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.RenderableMenu;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.api.enumeration.*;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketHandlerWrapper;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.shared.AvgCounter;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.qol.StructureLinking;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import imgui.ImGui;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiHoveredFlags;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.extension.implot.ImPlot;
import imgui.type.ImBoolean;
import imgui.type.ImString;

import java.util.ArrayList;
import java.util.List;


public class NetworkEditManipulationMenu implements RenderableMenu {
    public static final class ConfigureButton {
        private int hoveredId;
        private int lastFrame = -2;
        private boolean opened;

        public NetworkEditManipulationMenu render(SystemsContainer sc, Entity entity, String label, boolean available, RenderableMenu current) {
            boolean clicked = ImGui.button(label);
            if (!ImGui.isItemHovered() && !clicked) return null;

            int frame = ImGui.getFrameCount();
            if (hoveredId != entity.flags || lastFrame < frame - 1) {
                hoveredId = entity.flags;
                opened = false;
            }
            lastFrame = frame;
            if (!available) {
                if (current instanceof NetworkEditManipulationMenu preview && preview.entity == entity) {
                    preview.lastHover = ImGui.getTime();
                    if (clicked) preview.floating = false;
                }
                return null;
            }
            if (!clicked && (opened || !ImGui.isItemHovered(ImGuiHoveredFlags.DelayShort))) return null;
            opened = true;
            var preview = new NetworkEditManipulationMenu(sc, entity);
            preview.floating = !clicked;
            preview.lastHover = ImGui.getTime();
            return preview;
        }
    }

    private boolean floating;
    private double lastHover;
    private final SystemsContainer sc;
    private final Entity entity;

    private final StructureComponent structureComponent;
    private final NameComponent nameComponent;

    private final MinerComponent minerComponent;
    private final ResourceProcessorComponent resourceProcessorComponent;

    private static final ProcessingModule[] availableModules = ProcessingModule.values();

    private final AvgCounter backpressureAvgCounter = new AvgCounter();
    private final ConversionPicker conversionPicker;

    private record SettingsCandidate(
        Entity entity,
        StructureControlImpl control,
        String name,
        String rowLabel,
        int searchableLength,
        boolean alreadySharing
    ) {}

    private final ImString nameImString = new ImString();
    private final ImString settingsSearch = new ImString(100);
    private final ImBoolean windowOpen = new ImBoolean(true);
    private final OptionSubmenus<java.util.function.Function<StructureControl, PacketHandler>>
        packetHandlerOptionCache = new OptionSubmenus<>();
    private final String windowTitle;
    private final String settingsLinkPopupId;
    private final List<SettingsCandidate> settingsCandidates = new ArrayList<>();
    private final StringBuilder settingsLabelBuffer = new StringBuilder(128);
    private boolean settingsPopupOpen;
    private String settingsSearchQuery = "";
    private int cachedSharedNodeCount = -1;
    private String cachedSharedNodeText = "";

    private final float[] history = new float[10];

    public NetworkEditManipulationMenu(SystemsContainer sc, Entity entity) {
        this.sc = sc;
        this.entity = entity;

        this.structureComponent = StructureComponent.mapper.get(entity);
        this.nameComponent = NameComponent.mapper.get(entity);
        this.minerComponent = MinerComponent.mapper.get(entity);
        this.resourceProcessorComponent = ResourceProcessorComponent.mapper.get(entity);
        this.conversionPicker = resourceProcessorComponent == null
            ? null
            : new ConversionPicker(resourceProcessorComponent.resourceConversion());
        int nodeId = structureComponent == null ? 0 : structureComponent.structControl.id();
        this.windowTitle = "Configure node###node-settings-" + nodeId;
        this.settingsLinkPopupId = "Link node settings###link-settings-" + nodeId;
    }

    private void renderPacketHandlerMenu() {
        var packetHandlers = structureComponent.structControl.packetHandlers();
        ImGui.textWrapped("Handlers run from top to bottom. Drag a name to change priority. The first handler that processes a packet wins.");

        if (ImGui.button("Add new"))
            ImGui.openPopup("add new packet handler");

        if (ImGui.beginPopup("add new packet handler")) {
            ImGui.separatorText("Select packet handler creator");

            var packetHandlerCreators = sc.structureImplOptions().getPacketHandlerCreators();
            packetHandlerOptionCache.render(packetHandlerCreators, (name, creator) -> {
                var handler = creator.apply(structureComponent.structControl);
                structureComponent.structControl.addPacketHandler(handler);
                sc.notificationDisplay().addForEntity(entity, "Packet handler added",
                    "Packet handler added: " + name, NotificationType.INFO);
            });

            ImGui.endPopup();
        }

        var toDelete = -1;
        for (int i = 0; i < packetHandlers.length; i++) {
            var packetHandler = packetHandlers[i];

            var handlerName = DefaultImpl.displayName(packetHandler.packetHandler);
            ImGui.pushID(i);
            ImGui.textLink(handlerName);
            ImGui.popID();

            if (ImGui.isItemActive() && !ImGui.isItemHovered()) {
                int n_next = i + (ImGui.getMouseDragDelta(0).y < 0.0f ? -1 : 1);
                if (n_next >= 0 && n_next < packetHandlers.length) {
                    packetHandlers[i] = packetHandlers[n_next];
                    packetHandlers[n_next] = packetHandler;
                    ImGui.resetMouseDragDelta();
                }
            }
            ImGui.sameLine();
            ImGui.pushID(100 + i);
            if (ImGui.checkbox("Is enabled", packetHandler.enabled))
                packetHandler.enabled ^= true;
            ImGui.popID();

            ImGui.sameLine();
            ImGui.pushID(1000 + i);
            if (ImGui.button("Delete"))
                toDelete = i;
            ImGui.popID();
        }

        if (toDelete != -1) {
            var copy = new PacketHandlerWrapper[packetHandlers.length - 1];

            System.arraycopy(packetHandlers, 0, copy, 0, toDelete);
            int tailLength = packetHandlers.length - toDelete - 1;
            if (tailLength > 0)
                System.arraycopy(packetHandlers, toDelete + 1, copy, toDelete, tailLength);

            structureComponent.structControl.packetHandlers(copy);
        }
    }

    private void renderSharedMenu() {
        nameImString.set(nameComponent.name);
        if (ImGui.inputText("Node Name", nameImString))
            nameComponent.name = nameImString.get();

        ImGui.text("Network structure level: ");
        ImGui.sameLine();
        ImGui.text(structureComponent.level.name());
        ImGui.sameLine();
        ImGui.text(" Throughput: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(structureComponent.level.throughput));

        ImGui.sameLine();

        if (ImGui.button("Upgrade")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.STRUCTURE_UPDATE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e, entity);
            }
        }
        if (ImGui.isItemHovered())
            ImGui.setTooltip(ProductionTreeTable.amounts(StructurePrice.STRUCTURE_UPDATE.getCosts()));

        ImGui.text("AVG Backpressure: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(backpressureAvgCounter.accept(sc.networkModel().backpressure(entity))));

        renderSettingsSharingMenu();
        sc.uiServicesContainer().dataEditMenuRenderer().render(structureComponent.structControl);
    }

    private void renderSettingsSharingMenu() {
        var control = structureComponent.structControl;
        var entities = sc.mapSystem().getEngine().getEntities();
        int sharedNodeCount = 0;
        for (int i = 0, n = entities.size(); i < n; i++) {
            var candidateStructure = StructureComponent.mapper.get(entities.get(i));
            if (candidateStructure != null && control.sharesSettingsWith(candidateStructure.structControl))
                sharedNodeCount++;
        }

        ImGui.separatorText("Shared settings");
        if (sharedNodeCount > 1) {
            if (cachedSharedNodeCount != sharedNodeCount) {
                cachedSharedNodeCount = sharedNodeCount;
                cachedSharedNodeText = "Sharing settings with " + (sharedNodeCount - 1)
                    + " other node" + (sharedNodeCount == 2 ? "" : "s")
                    + ". Network data and packet handlers stay in sync.";
            }
            ImGui.textWrapped(cachedSharedNodeText);
        } else {
            ImGui.textWrapped("Only this node uses these settings. Link another node to share its network data and packet handlers.");
        }

        if (ImGui.button("Link settinws to another node...")) ImGui.openPopup(settingsLinkPopupId);
        if (sharedNodeCount > 1) {
            ImGui.sameLine();
            if (ImGui.button("Unlink settings")) {
                control.detachSettings();
                sc.notificationDisplay().addForEntity(entity, "Settings unlinked",
                    control.name() + " now uses an independent copy of its settings.", NotificationType.INFO);
            }
            if (ImGui.isItemHovered())
                ImGui.setTooltip("Detach from the shared group while keeping a copy of current data and packet handlers.");
        }
        if (!ImGui.beginPopup(settingsLinkPopupId)) {
            if (settingsPopupOpen) {
                settingsCandidates.clear();
                settingsPopupOpen = false;
            }
            return;
        }
        if (!settingsPopupOpen) {
            refreshSettingsCandidates();
            settingsSearchQuery = settingsSearch.get();
            settingsPopupOpen = true;
        }

        ImGui.textWrapped("Choose a source node. This replaces this node's current settings. Future changes to network data and packet handlers will be shared by every node in the source's settings group.");
        if (ImGui.inputTextWithHint("##settings-node-search", "Search by name, type, or location", settingsSearch)) {
            settingsSearchQuery = settingsSearch.get();
        }

        int matches = 0;
        ImGui.beginChild("Settings node results", 300.f, 240.f);
        for (int i = 0, n = settingsCandidates.size(); i < n; i++) {
            var candidate = settingsCandidates.get(i);
            if (!settingsSearchQuery.isEmpty()
                && !matchesSearch(candidate.rowLabel(), candidate.searchableLength(), settingsSearchQuery)) {
                continue;
            }
            matches++;

            ImGui.pushID(candidate.entity().flags);
            if (ImGui.selectable(candidate.rowLabel(), candidate.alreadySharing())) {
                if (!candidate.alreadySharing()
                    && entities.contains(candidate.entity(), true)
                    && new StructureLinking(candidate.control()).link(entity)) {
                    sc.notificationDisplay().addForEntity(entity, "Settings linked",
                        candidate.name() + " and " + control.name() + " now share network data and packet handlers.",
                        NotificationType.INFO);
                }
                ImGui.closeCurrentPopup();
            }
            ImGui.popID();
        }
        if (matches == 0) ImGui.textDisabled("No matching nodes.");
        ImGui.endChild();
        ImGui.endPopup();
    }

    private void refreshSettingsCandidates() {
        settingsCandidates.clear();
        var control = structureComponent.structControl;
        var entities = sc.mapSystem().getEngine().getEntities();
        var sb = settingsLabelBuffer;
        for (int i = 0, n = entities.size(); i < n; i++) {
            Entity candidate = entities.get(i);
            if (candidate == entity) continue;
            var candidateStructure = StructureComponent.mapper.get(candidate);
            if (candidateStructure == null) continue;

            var candidateControl = candidateStructure.structControl;
            var candidateName = NameComponent.mapper.get(candidate);
            int id = candidateControl.id();
            String name = candidateName == null || candidateName.name == null
                ? "Node " + id
                : candidateName.name;
            String type = ProductionTreeTable.label(candidateStructure.type);
            boolean alreadySharing = control.sharesSettingsWith(candidateControl);

            int searchableLength = formatSettingsCandidateLabel(
                sb, name, type, candidateControl.x(), candidateControl.y(), id, alreadySharing);
            settingsCandidates.add(new SettingsCandidate(
                candidate, candidateControl, name, sb.toString(), searchableLength, alreadySharing
            ));
        }
    }

    static int formatSettingsCandidateLabel(
        StringBuilder sb, String name, String type, int x, int y, int id, boolean alreadySharing
    ) {
        sb.setLength(0);
        sb.append(name)
            .append("  ·  ").append(type)
            .append("  (").append(x).append(", ").append(y).append(')')
            .append("  #").append(id);
        int searchableLength = sb.length();
        if (alreadySharing) sb.append("  (already sharing)");
        return searchableLength;
    }

    static boolean matchesSearch(String text, int textLength, String query) {
        int queryLen = query.length();
        int pos = 0;
        while (pos < queryLen) {
            while (pos < queryLen && Character.isWhitespace(query.charAt(pos))) pos++;
            int tokenStart = pos;
            while (pos < queryLen && !Character.isWhitespace(query.charAt(pos))) pos++;
            if (pos > tokenStart && !containsIgnoreCase(text, textLength, query, tokenStart, pos - tokenStart)) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsIgnoreCase(
        String haystack, int haystackLen, String needle, int needleOffset, int needleLen
    ) {
        int maxStart = haystackLen - needleLen;
        if (maxStart < 0) return false;
        char first = needle.charAt(needleOffset);
        char firstLower = Character.toLowerCase(first);
        char firstUpper = Character.toUpperCase(first);
        for (int i = 0; i <= maxStart; i++) {
            char c = haystack.charAt(i);
            if (c != firstLower && c != firstUpper && Character.toLowerCase(c) != firstLower) continue;
            if (haystack.regionMatches(true, i, needle, needleOffset, needleLen)) return true;
        }
        return false;
    }

    private void renderMinerMenu() {
        ImGui.text("Level: ");
        ImGui.sameLine();
        ImGui.text(minerComponent.level.name());
        ImGui.sameLine();
        ImGui.text(" base rate: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(minerComponent.level.extractionRate));

        ImGui.sameLine();
        if (ImGui.button(" Upgrade ")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.MINER_UPGRADE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e, entity);
            }
        }
        if (ImGui.isItemHovered())
            ImGui.setTooltip(ProductionTreeTable.amounts(StructurePrice.MINER_UPGRADE.getCosts()));
    }

    private void renderProcessorMenu() {
        ImGui.text("Level: ");
        ImGui.sameLine();
        ImGui.text(resourceProcessorComponent.level().name());
        ImGui.sameLine();
        ImGui.text(" (" + resourceProcessorComponent.level().ioMultiplier + "x)");

        ImGui.sameLine();
        if (ImGui.button(" Upgrade ")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.PROCESSOR_UPGRADE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e, entity);
            }
        }
        if (ImGui.isItemHovered())
            ImGui.setTooltip(ProductionTreeTable.amounts(StructurePrice.PROCESSOR_UPGRADE.getCosts()));

        ImGui.sameLine();
        ImGui.text("   Module:");
        ImGui.sameLine();
        ImGui.setNextItemWidth(220f);
        if (ImGui.beginCombo("##Module", ProductionTreeTable.label(resourceProcessorComponent.processingModule))) {
            for (ProcessingModule availableModule : availableModules) {
                var tech = Technology.required(availableModule);
                String moduleLabel = ProductionTreeTable.label(availableModule);
                if (!resourceProcessorComponent.research.unlocked(tech)) {
                    ImGui.textDisabled(moduleLabel + " / Research " + tech.title);
                    continue;
                }
                if (ImGui.selectable(moduleLabel, availableModule == resourceProcessorComponent.processingModule)) {
                    try {
                        sc.resourceProcessingSystem().installModule(entity, availableModule);
                    } catch (Exception ex) {
                        sc.errorDisplay().displayError(ex, entity);
                    }
                }
            }
            ImGui.endCombo();
        }
        if (ImGui.isItemHovered())
            ImGui.setTooltip("Module install cost: " + ProductionTreeTable.amounts(StructurePrice.INSTALL_MODULE.getCosts()));

        if (ImGui.beginTabBar("ProcessorTabs")) {
            if (ImGui.beginTabItem("Conversion")) {
                var currentConversion = resourceProcessorComponent.resourceConversion();
                ImGui.textUnformatted("Active: " + (currentConversion == null ? "None" : ProductionTreeTable.label(currentConversion)));

                float tableHeight = Math.max(190f, ImGui.getContentRegionAvailY() - 122f);
                var action = conversionPicker.render(resourceProcessorComponent, tableHeight, false, false);
                if (action.clearRecipe()) {
                    resourceProcessorComponent.setResourceConversion(null);
                    conversionPicker.setInlineError(null);
                } else if (action.conversion() != null) {
                    var chosen = action.conversion();
                    try {
                        if (action.installModuleIfNeeded()
                            && chosen.requiredModule() != resourceProcessorComponent.processingModule) {
                            sc.resourceProcessingSystem().installModule(entity, chosen.requiredModule());
                        }
                        resourceProcessorComponent.setResourceConversion(chosen);
                        conversionPicker.setInlineError(null);
                    } catch (Exception ex) {
                        if (action.installModuleIfNeeded()) {
                            conversionPicker.setInlineError(ex.getMessage() == null ? "Cannot install module" : ex.getMessage());
                        } else {
                            sc.errorDisplay().displayError(ex, entity);
                        }
                    }
                }
                ImGui.endTabItem();
            }
            if (ImGui.beginTabItem("Workload plot")) {
                if (ImPlot.beginPlot("CPU Workload History")) {
                    sc.game().getWorkloadProvider().historyOf(Flags.extractId(entity.flags), history);
                    ImPlot.plotLine("Workload", history);
                    ImPlot.endPlot();
                }
                ImGui.endTabItem();
            }
            ImGui.endTabBar();
        }
    }

    private static String tabItemNameByType(StructureType type) {
        return StructureIcons.icon(type) + " " + type.name();
    }

    private void renderCopyPasteBuffer() {
        sc.clipboard().renderMenu();
    }

    @Override
    public boolean render() {
        boolean close = EscapeKeyInput.consumePress();
        float screenWidth = ImGui.getIO().getDisplaySizeX();
        float screenHeight = ImGui.getIO().getDisplaySizeY();
        float width = Math.min(780, screenWidth - 30);
        float height = Math.min(600, screenHeight - 30);
        if (floating) {
            float mouseX = ImGui.getMousePosX();
            float x = mouseX + width + 12 <= screenWidth ? mouseX + 12 : Math.max(0, mouseX - width - 12);
            float y = Math.clamp(ImGui.getMousePosY() - 45, 0, screenHeight - height);
            ImGui.setNextWindowPos(x, y, ImGuiCond.Appearing);
        } else UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(width, height, ImGuiCond.Appearing);
        windowOpen.set(true);
        if (ImGui.begin(windowTitle, windowOpen)) {
            if (floating && ImGui.isWindowHovered(ImGuiHoveredFlags.RootAndChildWindows)) {
                lastHover = ImGui.getTime();
                if (ImGui.isMouseClicked(0)) floating = false;
            }
            if (ImGui.button("Done")) close = true;
            ImGui.sameLine();
            ImGui.textUnformatted(StructureIcons.name(structureComponent.structControl));

            if (ImGui.beginTabBar("Menus")) {
                if (ImGui.beginTabItem("Settings")) {
                    renderSharedMenu();
                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("Inventory")) {
                    renderInventoryTab();
                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("Log")) {
                    UiUtils.renderLog(entity);
                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("Packet handlers")) {
                    renderPacketHandlerMenu();
                    ImGui.endTabItem();
                }

                if ((minerComponent != null || resourceProcessorComponent != null)
                    && ImGui.beginTabItem(tabItemNameByType(structureComponent.type))) {
                    switch (structureComponent.type) {
                        case MINER -> renderMinerMenu();
                        case PROCESSOR -> renderProcessorMenu();
                    }

                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("CopyPaste buffer")) {
                    renderCopyPasteBuffer();
                    ImGui.endTabItem();
                }

                ImGui.endTabBar();
            }
        }
        ImGui.end();
        return close || !windowOpen.get() || (floating && ImGui.getTime() - lastHover > 0.35);
    }

    private void renderInventoryTab() {
        long used = structureComponent.inventoryLimit - structureComponent.structControl.freeInventorySpace();
        ImGui.progressBar((float) used / structureComponent.inventoryLimit, -1, 18,
            "Used   " + used + " / " + structureComponent.inventoryLimit);

        ImGui.beginDisabled(used <= 0);
        if (UiUtils.dangerButton("Clear all")) ImGui.openPopup("ConfirmClearNodeInventory");
        ImGui.endDisabled();

        if (ImGui.beginPopupModal("ConfirmClearNodeInventory", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.textWrapped("Delete all resources from " + StructureIcons.name(structureComponent.structControl) + "?");
            if (UiUtils.dangerButton("Delete all")) {
                sc.structureSystem().clearResources(entity);
                ImGui.closeCurrentPopup();
            }
            ImGui.sameLine();
            if (ImGui.button("Cancel") || EscapeKeyInput.consumePress()) ImGui.closeCurrentPopup();
            ImGui.endPopup();
        }

        if (!ImGui.beginTable("Structure resources", 3, ImGuiTableFlags.RowBg | ImGuiTableFlags.ScrollY)) return;
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount", ImGuiTableColumnFlags.WidthFixed, 100);
        ImGui.tableSetupColumn("Action", ImGuiTableColumnFlags.WidthFixed, 80);
        ImGui.tableSetupScrollFreeze(0, 1);
        ImGui.tableHeadersRow();

        boolean empty = true;
        for (var type : ResourceType.VALUES) {
            long amount = structureComponent.resources.getOrDefault(type, 0L);
            if (amount <= 0) continue;
            empty = false;
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            String label = ProductionTreeTable.label(type);
            ImGui.textUnformatted(label);
            if (ImGui.isItemHovered()) ImGui.setTooltip(label + "\n" + type.getDescription());
            ImGui.tableSetColumnIndex(1);
            ImGui.textUnformatted(Long.toString(amount));
            ImGui.tableSetColumnIndex(2);
            ImGui.pushID(type.ordinal());
            if (UiUtils.dangerSmallButton("Delete")) {
                sc.structureSystem().deleteResources(type, amount, entity);
            }
            ImGui.popID();
        }
        if (empty) {
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.textDisabled("No resources stored");
        }
        ImGui.endTable();
    }
}
