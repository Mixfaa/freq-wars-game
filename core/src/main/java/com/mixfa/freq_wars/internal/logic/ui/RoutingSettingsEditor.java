package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.api.nsdata.RoutingSettings;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.internal.logic.ui.window.SettingsWindow;
import imgui.ImGui;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.StreamSupport;

/** ImGui editor for {@link NetworkStructData.RoutingData} (predicates, target selectors, and observers). */
final class RoutingSettingsEditor {
    private static final int LIST_TABLE_FLAGS =
        ImGuiTableFlags.RowBg | ImGuiTableFlags.BordersInnerH | ImGuiTableFlags.SizingStretchProp;

    private final SystemsContainer sc;
    private final ChannelDataEditor channelEditor;
    private final OptionSubmenus<Function<StructureControl, PacketRoutingPredicate>> predicateOptions = new OptionSubmenus<>();
    private final OptionSubmenus<Function<StructureControl, RoutingTargetSelector>> selectorOptions = new OptionSubmenus<>();
    private final OptionSubmenus<Function<StructureControl, RoutingObserver>> observerOptions = new OptionSubmenus<>();

    RoutingSettingsEditor(SystemsContainer sc, ChannelDataEditor channelEditor) {
        this.sc = sc;
        this.channelEditor = channelEditor;
    }

    void render(StructureControlImpl control, NetworkStructData.RoutingData routingData) {
        if (routingData == null) return;

        var settings = routingData.getRoutingSettings();
        boolean packetsFullMatch = settings.packetsMustMatchFully();
        boolean targetsFullMatch = settings.targetsMustMatchFully();
        float checkboxesWidth = ImGui.calcTextSizeX("Packets match ALL predicates")
            + ImGui.calcTextSizeX("Targets match ALL selectors")
            + ImGui.getFrameHeight() * 2f + 32f;
        if (ImGui.checkbox("Packets match ALL predicates", packetsFullMatch))
            settings.packetsMustMatchFully(!packetsFullMatch);
        if (ImGui.getContentRegionAvailX() >= checkboxesWidth) ImGui.sameLine();
        if (ImGui.checkbox("Targets match ALL selectors", targetsFullMatch))
            settings.targetsMustMatchFully(!targetsFullMatch);

        float removeColWidth = NetworkDataEditMenuRenderer.buttonWidth("X") + 8f;
        renderPredicates(control, settings, removeColWidth);
        renderSelectors(control, settings, removeColWidth);
        renderObservers(control, settings, removeColWidth);
    }

    private void renderPredicates(StructureControlImpl control, RoutingSettings settings, float removeColWidth) {
        ImGui.separatorText("Predicates (" + (settings.packetsMustMatchFully() ? "AND" : "OR") + ")");
        if (ImGui.smallButton("+ Add predicate")) ImGui.openPopup("add-packet-routing-predicate");
        if (ImGui.beginPopup("add-packet-routing-predicate")) {
            var creators = sc != null ? sc.structureImplOptions().getPacketRoutingPredicateCreators()
                : Map.<String, Function<StructureControl, PacketRoutingPredicate>>of();
            if (creators.isEmpty())
                ImGui.textDisabled("Compile a PacketRoutingPredicate class in Java Scripts first.");
            predicateOptions.render(creators, (name, creator) -> {
                try {
                    settings.predicates().add(creator.apply(control));
                    sc.notificationDisplay().addForEntity(control.entity(), "Routing predicate added", "Added " + name, NotificationType.INFO);
                } catch (RuntimeException e) {
                    sc.errorDisplay().displayError(e, control.entity());
                }
            });
            ImGui.endPopup();
        }

        if (settings.predicates().isEmpty()) {
            ImGui.textDisabled("No predicates configured (no packets will be routed).");
            return;
        }

        boolean multi = settings.predicates().size() > 1;
        boolean anyEditable = sc != null && settings.predicates().stream()
            .anyMatch(p -> p instanceof PacketRoutingPredicate.ByType || p instanceof PacketRoutingPredicate.ByResource);
        float actionsWidth = removeColWidth;
        if (multi) actionsWidth += NetworkDataEditMenuRenderer.buttonWidth("^") + NetworkDataEditMenuRenderer.buttonWidth("v") + 8f;
        if (anyEditable) actionsWidth += NetworkDataEditMenuRenderer.buttonWidth("Edit") + 4f;

        int toDelete = -1;
        int swapA = -1, swapB = -1;
        if (ImGui.beginTable("RoutingPredicates", 2, LIST_TABLE_FLAGS)) {
            ImGui.tableSetupColumn("Predicate", ImGuiTableColumnFlags.WidthStretch);
            ImGui.tableSetupColumn("Actions", ImGuiTableColumnFlags.WidthFixed, actionsWidth);
            for (int i = 0; i < settings.predicates().size(); i++) {
                var predicate = settings.predicates().get(i);
                boolean editable = predicate instanceof PacketRoutingPredicate.ByType
                    || predicate instanceof PacketRoutingPredicate.ByResource;
                ImGui.tableNextRow();
                ImGui.pushID(2000 + i);

                ImGui.tableSetColumnIndex(0);
                ImGui.alignTextToFramePadding();
                ImGui.textUnformatted(predicate.displayName());
                if (editable && sc != null && ImGui.isItemClicked(ImGuiMouseButton.Right)) {
                    sc.uiServicesContainer().settingsWindowManager().showSettingsWindow(predicateEditor(predicate));
                }

                ImGui.tableSetColumnIndex(1);
                boolean drewAny = false;
                if (multi) {
                    ImGui.beginDisabled(i == 0);
                    if (ImGui.button("^") && i > 0) { swapA = i; swapB = i - 1; }
                    ImGui.endDisabled();
                    ImGui.sameLine(0, 4);
                    ImGui.beginDisabled(i + 1 >= settings.predicates().size());
                    if (ImGui.button("v") && i + 1 < settings.predicates().size()) { swapA = i; swapB = i + 1; }
                    ImGui.endDisabled();
                    drewAny = true;
                }
                if (editable && sc != null) {
                    if (drewAny) ImGui.sameLine(0, 4);
                    if (ImGui.button("Edit")) {
                        sc.uiServicesContainer().settingsWindowManager().showSettingsWindow(predicateEditor(predicate));
                    }
                    drewAny = true;
                }
                if (drewAny) ImGui.sameLine(0, 4);
                if (ImGui.button("X")) toDelete = i;
                if (ImGui.isItemHovered()) ImGui.setTooltip("Remove predicate");

                ImGui.popID();
            }
            ImGui.endTable();
        }
        if (swapA >= 0 && swapB >= 0) Collections.swap(settings.predicates(), swapA, swapB);
        if (toDelete >= 0) settings.predicates().remove(toDelete);
    }

    private void renderSelectors(StructureControlImpl control, RoutingSettings settings, float removeColWidth) {
        ImGui.separatorText("Target selectors (" + (settings.targetsMustMatchFully() ? "AND" : "OR") + ")");
        if (ImGui.smallButton("+ Add target selector")) ImGui.openPopup("add-routing-target-selector");
        if (ImGui.beginPopup("add-routing-target-selector")) {
            var creators = sc != null ? sc.structureImplOptions().getRoutingTargetSelectorCreators()
                : Map.<String, Function<StructureControl, RoutingTargetSelector>>of();
            if (creators.isEmpty())
                ImGui.textDisabled("Compile a RoutingTargetSelector class in Java Scripts first.");
            selectorOptions.render(creators, (name, creator) -> {
                try {
                    settings.targetSelectors().add(creator.apply(control));
                    sc.notificationDisplay().addForEntity(control.entity(), "Target selector added", "Added " + name, NotificationType.INFO);
                } catch (RuntimeException e) {
                    sc.errorDisplay().displayError(e, control.entity());
                }
            });
            ImGui.endPopup();
        }

        if (settings.targetSelectors().isEmpty()) {
            ImGui.textDisabled("No target selectors configured.");
            return;
        }

        int toDelete = -1;
        if (ImGui.beginTable("RoutingSelectors", 2, LIST_TABLE_FLAGS)) {
            ImGui.tableSetupColumn("Selector", ImGuiTableColumnFlags.WidthStretch);
            ImGui.tableSetupColumn("Remove", ImGuiTableColumnFlags.WidthFixed, removeColWidth);
            for (int i = 0; i < settings.targetSelectors().size(); i++) {
                var selector = settings.targetSelectors().get(i);
                ImGui.tableNextRow();
                ImGui.pushID(3000 + i);

                ImGui.tableSetColumnIndex(0);
                ImGui.alignTextToFramePadding();
                ImGui.textUnformatted(selector.displayName());
                renderSelectorConfig(control, settings, i, selector);

                ImGui.tableSetColumnIndex(1);
                if (ImGui.button("X")) toDelete = i;
                if (ImGui.isItemHovered()) ImGui.setTooltip("Remove selector");

                ImGui.popID();
            }
            ImGui.endTable();
        }
        if (toDelete >= 0) settings.targetSelectors().remove(toDelete);
    }

    private void renderSelectorConfig(StructureControlImpl control, RoutingSettings settings,
                                      int index, RoutingTargetSelector selector) {
        switch (selector) {
            case RoutingTargetSelector.FromList fromList -> {
                ImGui.indent(12f);
                var game = GameCtx.instance();
                if (game == null) {
                    ImGui.textDisabled("No active game session.");
                } else {
                    ImGui.textDisabled("Only reachable selected targets can receive packets.");
                    var targets = StreamSupport.stream(game.allStructures().spliterator(), false)
                        .filter(target -> target.id() != control.id())
                        .sorted(Comparator.comparingInt(StructureControl::id))
                        .map(StructureControlImpl.class::cast)
                        .toList();
                    if (targets.isEmpty()) ImGui.textDisabled("No other structures are available.");
                    for (var target : targets) {
                        ImGui.pushID(target.id());
                        boolean selected = fromList.targetIds().contains(target.id());
                        if (ImGui.checkbox(StructureIcons.name(target), selected))
                            settings.targetSelectors().set(index, fromList.withTarget(target.id(), !selected));
                        ImGui.popID();
                    }
                }
                ImGui.unindent(12f);
            }
            case RoutingTargetSelector.ByStructureType byStructureType -> {
                ImGui.indent(12f);
                if (ImGui.beginTable("ByStructType" + index, 2)) {
                    for (StructureType type : StructureType.VALUES) {
                        ImGui.tableNextColumn();
                        boolean enabled = byStructureType.structureTypes().contains(type);
                        if (ImGui.checkbox(ProductionTreeTable.label(type), enabled)) {
                            if (enabled) byStructureType.structureTypes().remove(type);
                            else byStructureType.structureTypes().add(type);
                        }
                    }
                    ImGui.endTable();
                }
                ImGui.unindent(12f);
            }
            case RoutingTargetSelector.ByChannel byChannel -> {
                ImGui.indent(12f);
                ImGui.pushID(4000 + index);
                channelEditor.renderChannelSetEditor("Target channels", byChannel.channels(), byChannel, false);
                ImGui.popID();
                ImGui.unindent(12f);
            }
            default -> {
            }
        }
    }

    private void renderObservers(StructureControlImpl control, RoutingSettings settings, float removeColWidth) {
        ImGui.separatorText("Routing observers");
        if (ImGui.smallButton("+ Add observer")) ImGui.openPopup("add-routing-observer");
        if (ImGui.beginPopup("add-routing-observer")) {
            var creators = sc != null ? sc.structureImplOptions().getRoutingObserverCreators()
                : Map.<String, Function<StructureControl, RoutingObserver>>of();
            if (creators.isEmpty())
                ImGui.textDisabled("Compile a RoutingObserver class in Java Scripts first.");
            observerOptions.render(creators, (name, creator) -> {
                try {
                    settings.observers().add(creator.apply(control));
                    sc.notificationDisplay().addForEntity(control.entity(), "Routing observer added", "Added " + name, NotificationType.INFO);
                } catch (RuntimeException e) {
                    sc.errorDisplay().displayError(e, control.entity());
                }
            });
            ImGui.endPopup();
        }

        if (settings.observers().isEmpty()) {
            ImGui.textDisabled("No routing observers.");
            return;
        }

        int toDelete = -1;
        if (ImGui.beginTable("RoutingObservers", 2, LIST_TABLE_FLAGS)) {
            ImGui.tableSetupColumn("Observer", ImGuiTableColumnFlags.WidthStretch);
            ImGui.tableSetupColumn("Remove", ImGuiTableColumnFlags.WidthFixed, removeColWidth);
            for (int i = 0; i < settings.observers().size(); i++) {
                var observer = settings.observers().get(i);
                ImGui.tableNextRow();
                ImGui.pushID(5000 + i);
                ImGui.tableSetColumnIndex(0);
                ImGui.alignTextToFramePadding();
                ImGui.textUnformatted(observer.displayName());
                ImGui.tableSetColumnIndex(1);
                if (ImGui.button("X")) toDelete = i;
                if (ImGui.isItemHovered()) ImGui.setTooltip("Remove observer");
                ImGui.popID();
            }
            ImGui.endTable();
        }
        if (toDelete >= 0) settings.observers().remove(toDelete);
    }

    private static SettingsWindow predicateEditor(PacketRoutingPredicate packetRoutingPredicate) {
        return new SettingsWindow.Impl("Edit: " + packetRoutingPredicate.displayName()) {
            @Override
            public boolean render() {
                switch (packetRoutingPredicate) {
                    case PacketRoutingPredicate.ByType byType -> {
                        for (var type : PacketRoutingPredicate.ByType.availableTypes) {
                            boolean enabled = byType.isTypeEnabled(type);
                            if (ImGui.checkbox(type.getSimpleName(), enabled)) {
                                if (enabled) byType.packetTypes().remove(type);
                                else byType.packetTypes().add(type);
                            }
                        }
                    }
                    case PacketRoutingPredicate.ByResource byResource -> {
                        for (ResourceType type : ResourceType.VALUES) {
                            boolean enabled = byResource.resourceTypes().contains(type);
                            if (ImGui.checkbox(ProductionTreeTable.label(type), enabled)) {
                                if (enabled) byResource.resourceTypes().remove(type);
                                else byResource.resourceTypes().add(type);
                            }
                        }
                    }
                    default -> ImGui.text("Unsupported predicate type: " + packetRoutingPredicate.getClass().getSimpleName());
                }
                return false;
            }
        };
    }
}
