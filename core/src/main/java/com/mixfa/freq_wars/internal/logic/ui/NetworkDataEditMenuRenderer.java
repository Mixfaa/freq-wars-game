package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.Copyable;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.internal.logic.ui.window.SettingsWindow;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiMouseButton;
import imgui.type.ImDouble;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class NetworkDataEditMenuRenderer {
    private final ImDouble selectedDataNumberField = new ImDouble();
    private final ImString selectedDataStringField = new ImString();
    private final ImString newDataNameField = new ImString();
    private final ImString newDataTagField = new ImString();
    private final ImInt newDataType = new ImInt(0);
    private static final NetworkStructData.DataType[] dataTypes = NetworkStructData.DataType.values();
    private static final String[] dataTypeNames = Arrays.stream(dataTypes).map(Enum::name).toArray(String[]::new);

    private final List<NetworkStructData> dataToDelete = new ArrayList<>();

    private final ImFloat tempFloat = new ImFloat();

    private final CopypasteBuffer clipboard;
    private final SystemsContainer sc;
    private final OptionSubmenusCache<Function<StructureControl, PacketRoutingPredicate>>
        packetRoutingPredicateOptionCache = new OptionSubmenusCache<>();
    private final OptionSubmenusCache<Function<StructureControl, RoutingTargetSelector>>
        routingTargetSelectorOptionCache = new OptionSubmenusCache<>();

    public NetworkDataEditMenuRenderer(CopypasteBuffer clipboard, SystemsContainer sc) {
        this.clipboard = clipboard;
        this.sc = sc;
    }

    private final Map<NetworkStructData, ImString> filters = new WeakHashMap<>();

    private String filter(NetworkStructData data) {
        var field = filters.computeIfAbsent(data, _ -> new ImString(80));
        ImGui.inputTextWithHint("##filter", "Filter resources", field);
        ImGui.sameLine();
        if (ImGui.button("Clear")) field.set("");
        return field.get();
    }

    private void preset(String name, Set<ResourceType> selected, Map<ResourceType, Long> inputs) {
        if (ImGui.button(name)) {
            selected.clear();
            selected.addAll(inputs.keySet());
        }
        if (ImGui.isItemHovered()) ImGui.setTooltip("Replace selection with " + ProductionTreeTable.amounts(inputs));
    }

    private void requests(StructureControlImpl node, NetworkStructData.ResourceData data) {
        var selected = data.getResourceTypes();
        var consumer = ResourceConsumerComponent.mapper.get(node.entity);
        var processor = ResourceProcessorComponent.mapper.get(node.entity);
        ImGui.textWrapped("Connected suppliers can send the selected resources. Presets replace the selection.");
        if (consumer != null) {
            preset("Operating supplies", selected, consumer.resources);
            ImGui.sameLine();
        } else if (processor != null && processor.resourceConversion() != null) {
            preset("Recipe inputs", selected, processor.conversionInputs);
            ImGui.sameLine();
        }
        if (ImGui.button("All")) selected.addAll(Arrays.asList(ResourceType.VALUES));
        ImGui.sameLine();
        if (ImGui.button("None")) selected.clear();
        ImGui.textWrapped(selected.isEmpty() ? "Nothing requested" : selected.stream().sorted()
            .map(ProductionTreeTable::label).collect(java.util.stream.Collectors.joining(", ")));
        String query = filter(data);
        ImGui.beginChild("Choices", 0, ImGui.getTextLineHeightWithSpacing() * 9);
        for (var type : ResourceType.VALUES) {
            if (!ProductionTreeTable.matches(type, query)) continue;
            if (ImGui.checkbox(ProductionTreeTable.label(type), selected.contains(type))) {
                if (!selected.remove(type)) selected.add(type);
            }
        }
        ImGui.endChild();
    }

    public void render(StructureControlImpl structControl) {
        ImGui.separatorText("Node settings");
        ImGui.pushID(structControl.id());
        ImGui.textDisabled(DefaultImpl.displayName(StructureComponent.mapper.get(structControl.entity).impl));

        int i = -1;
        for (NetworkStructData data : structControl.data()) {
            ++i;
            if (data instanceof NetworkStructData.BooleanData toggle) {
                if (ImGui.checkbox("##toggle" + i, toggle.isValue())) toggle.setValue(!toggle.isValue());
                ImGui.sameLine();
            }
            String summary = switch (data) {
                case NetworkStructData.ResourceData r -> "  (" + r.getResourceTypes().size() + " selected)";
                case NetworkStructData.NumberData n -> "  " + n.getValue();
                default -> "";
            };
            if (ImGui.treeNode(data.name() + summary + "###setting" + i)) {
                ImGui.textDisabled(data.tag() == null ? "Custom data" : data.tag());
                if (ImGui.button(Utils.makeImGuiId("Delete data", i)))
                    dataToDelete.add(data);

                if (data instanceof Copyable<?> copyable) {
                    ImGui.sameLine();
                    clipboard.renderCopy(copyable);
                    ImGui.sameLine();
                    clipboard.renderPaste(copyable);
                }

                switch (data) {
                    case NetworkStructData.BooleanData booleanData -> {
                        ImGui.textDisabled(booleanData.isValue() ? "On" : "Off");
                    }
                    case NetworkStructData.NumberData numberData -> {
                        if (DefaultImpl.STOCK_LIMIT.equals(numberData.tag()))
                            ImGui.textWrapped("Request more when stock falls below this number. Zero accepts unlimited deliveries and stops core refills.");
                        selectedDataNumberField.set(numberData.getValue().doubleValue());
                        if (ImGui.inputDouble("value", selectedDataNumberField))
                            numberData.setValue(selectedDataNumberField.get());
                    }
                    case NetworkStructData.StringData stringData -> {
                        selectedDataStringField.set(stringData.getValue() == null ? "" : stringData.getValue());
                        if (ImGui.inputText("value", selectedDataStringField))
                            stringData.setValue(selectedDataStringField.get());
                    }
                    case NetworkStructData.ResourceData resources -> requests(structControl, resources);
                    case NetworkStructData.ConnectionSelectData connectionSelectData -> {
                        if (ImGui.button("Enable all")) {
                            connectionSelectData.getSelectedConnections().clear();
                            connectionSelectData.setInverted(true);
                        }
                        ImGui.sameLine();
                        if (ImGui.button("Disable all")) {
                            connectionSelectData.getSelectedConnections().clear();
                            connectionSelectData.setInverted(false);
                        }
                        ImGui.textDisabled(connectionSelectData.isInverted()
                            ? "New connections start enabled" : "New connections start disabled");
                        var selected = connectionSelectData.getSelectedConnections();
                        for (var port : structControl.ports()) {
                            if (ImGui.checkbox(Utils.makeImGuiId(StructureIcons.name(port), port.id()), connectionSelectData.isEnabled(port))) {
                                if (selected.contains(port.id())) selected.remove(port.id());
                                else selected.add(port.id());
                            }
                        }
                    }
                    case NetworkStructData.WorkloadData workloadData -> {
                        ImGui.text("Load: ");
                        ImGui.sameLine();
                        ImGui.progressBar(workloadData.load());
                    }
                    case NetworkStructData.BalancingData balancingData -> {
                        ImGui.textWrapped("Set each port's share from 0 to 1. Unassigned amounts stay here.");
                        var table = balancingData.getTable();
                        var ports = structControl.ports();
                        String query = filter(balancingData);
                        if (ports.isEmpty()) ImGui.textDisabled("Connect an output port to assign shares.");
                        for (var entry : table.entrySet()) {
                            if (!ProductionTreeTable.matches(entry.getKey(), query)) continue;
                            var resourceType = entry.getKey();
                            var balanceMap = entry.getValue();

                            if (ImGui.treeNode(ProductionTreeTable.label(resourceType))) {
                                for (var port : ports) {
                                    var key = port.id();
                                    var value = balanceMap.getOrDefault(key, 0.f);

                                    tempFloat.set(value);
                                    if (ImGui.inputFloat(Utils.makeImGuiId(StructureIcons.name(port), key), tempFloat))
                                        balanceMap.put(port.id(), Math.clamp(tempFloat.get(), 0f, 1f));
                                    ImGui.sameLine();
                                    if (ImGui.button(Utils.makeImGuiId("Delete", key)))
                                        balanceMap.delete(key);
                                }

                                ImGui.treePop();
                            }
                        }
                    }
                    case NetworkStructData.RoutingData routingData -> {
                        renderRoutingSettings(
                            structControl.structureComponent(),
                            sc
                        );
                    }
                    default -> ImGui.text("Undefined");
                }
                ImGui.treePop();
            }
        }

        if (ImGui.treeNode("Add custom data")) {
            ImGui.inputText("New data object name", newDataNameField);
            ImGui.inputText("New data object tag", newDataTagField);
            ImGui.combo("Data object type", newDataType, dataTypeNames);
            if (ImGui.button("Add data object")) {
                var type = dataTypes[newDataType.get()];
                var tag = newDataTagField.get();
                var nsData = type.creator.apply(newDataNameField.get(), tag.isBlank() ? null : tag, structControl.id());

                structControl.data().add(nsData);
            }

            ImGui.treePop();
        }

        if (!dataToDelete.isEmpty()) {
            dataToDelete.forEach(structControl.data()::remove);
            dataToDelete.clear();
        }
        ImGui.popID();
    }

    private SettingsWindow predicateEditor(PacketRoutingPredicate packetRoutingPredicate) {
        return new SettingsWindow.Impl("Edit: " + packetPredicateName(packetRoutingPredicate)) {
            private final PacketRoutingPredicate predicate = packetRoutingPredicate;

            @Override
            public boolean render() {
                switch (predicate) {
                    case PacketRoutingPredicate.ByType byType -> {
                        for (var type : PacketRoutingPredicate.ByType.availableTypes) {
                            var enabled = byType.isTypeEnabled(type);
                            if (ImGui.checkbox(type.getSimpleName(), enabled))
                                if (enabled)
                                    byType.packetTypes().remove(type);
                                else
                                    byType.packetTypes().add(type);
                        }
                    }
                    case PacketRoutingPredicate.ByResource byResource -> {
                        for (ResourceType type : ResourceType.VALUES) {
                            var enabled = byResource.resourceTypes().contains(type);
                            if (ImGui.checkbox(ProductionTreeTable.label(type), enabled)) {
                                if (enabled)
                                    byResource.resourceTypes().remove(type);
                                else
                                    byResource.resourceTypes().add(type);
                            }
                        }
                    }
                    default -> ImGui.text("Unsupported predicate type: " + predicate.getClass().getSimpleName());
                }

                return false;
            }
        };
    }

    private void renderRoutingSettings(StructureComponent structureComponent, SystemsContainer sc) {
        var routingData = structureComponent.structControl.findFirstDataOfClass(NetworkStructData.RoutingData.class);
        if (routingData == null || !ImGui.treeNode("Packet routing rules")) return;

        var settings = routingData.getRoutingSettings();
        var control = structureComponent.structControl;
        ImGui.textWrapped("Predicates run from top to bottom; the first non-SKIP result selects routing mode.");
        if (ImGui.button("Add predicate")) ImGui.openPopup("add-packet-routing-predicate");
        if (ImGui.beginPopup("add-packet-routing-predicate")) {
            var creators = sc.structureImplOptions().getPacketRoutingPredicateCreators();
            if (creators.isEmpty()) ImGui.textDisabled("Compile a PacketRoutingPredicate class in Java Scripts first.");
            renderOptionSubmenus(packetRoutingPredicateOptionCache, creators, (name, creator) -> {
                try {
                    settings.predicates().add(creator.apply(control));
                    sc.notificationDisplay().add("Routing predicate added", "Added " + name, NotificationType.INFO);
                } catch (RuntimeException e) {
                    sc.errorDisplay().displayError(e);
                }
            });
            ImGui.endPopup();
        }

        int predicateToDelete = -1;
        for (int i = 0; i < settings.predicates().size(); i++) {
            var predicate = settings.predicates().get(i);
            ImGui.pushID(2000 + i);
            if (i > 0 && ImGui.button("Up")) Collections.swap(settings.predicates(), i, i - 1);
            if (i > 0) ImGui.sameLine();
            ImGui.text(packetPredicateName(predicate));
            if (ImGui.isItemClicked(ImGuiMouseButton.Right)) {
                sc.uiServicesContainer()
                    .settingsWindowManager()
                    .showSettingsWindow(predicateEditor(predicate));
            }
            ImGui.sameLine();
            if (i + 1 < settings.predicates().size() && ImGui.button("Down"))
                Collections.swap(settings.predicates(), i, i + 1);
            ImGui.sameLine();
            if (ImGui.button("Remove")) predicateToDelete = i;
            ImGui.popID();
        }
        if (predicateToDelete >= 0) settings.predicates().remove(predicateToDelete);

        ImGui.separatorText("Target selectors (combined with OR)");
        if (ImGui.button("Add target selector")) ImGui.openPopup("add-routing-target-selector");
        if (ImGui.beginPopup("add-routing-target-selector")) {
            var creators = sc.structureImplOptions().getRoutingTargetSelectorCreators();
            if (creators.isEmpty()) ImGui.textDisabled("Compile a RoutingTargetSelector class in Java Scripts first.");
            renderOptionSubmenus(routingTargetSelectorOptionCache, creators, (name, creator) -> {
                try {
                    settings.targetSelectors().add(creator.apply(control));
                    sc.notificationDisplay().add("Target selector added", "Added " + name, NotificationType.INFO);
                } catch (RuntimeException e) {
                    sc.errorDisplay().displayError(e);
                }
            });
            ImGui.endPopup();
        }

        int selectorToDelete = -1;
        for (int i = 0; i < settings.targetSelectors().size(); i++) {
            var selector = settings.targetSelectors().get(i);
            ImGui.pushID(3000 + i);
            ImGui.text(targetSelectorName(selector));
            ImGui.sameLine();
            if (ImGui.button("Remove")) selectorToDelete = i;
            ImGui.popID();

            switch (selector) {
                case RoutingTargetSelector.FromList fromList -> {
                    ImGui.separatorText("Select targets from list");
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
                            String label = StructureIcons.name(target);
                            if (ImGui.checkbox(label, selected))
                                settings.targetSelectors().set(i, fromList.withTarget(target.id(), !selected));
                            ImGui.popID();
                        }
                    }
                }
                case RoutingTargetSelector.ByStructureType byStructureType -> {
                    for (StructureType type : StructureType.VALUES) {
                        var enabled = byStructureType.structureTypes().contains(type);
                        if (ImGui.checkbox(StructureIcons.icon(type) + type.name(), enabled))
                            if (enabled)
                                byStructureType.structureTypes().remove(type);
                            else
                                byStructureType.structureTypes().add(type);
                    }
                }
                default -> {
                }
            }
        }
        if (selectorToDelete >= 0) settings.targetSelectors().remove(selectorToDelete);
        ImGui.treePop();
    }

    private static <T> void renderOptionSubmenus(
        OptionSubmenusCache<T> cache,
        Map<String, T> options,
        BiConsumer<String, T> onSelected
    ) {
        var parsed = cache.get(options);
        for (var option : parsed.directOptions()) {
            if (ImGui.selectable(option.label())) onSelected.accept(option.name(), option.value());
        }
        for (var submenu : parsed.submenus()) {
            if (ImGui.beginMenu(submenu.name())) {
                for (var option : submenu.options()) {
                    if (ImGui.selectable(option.label())) onSelected.accept(option.name(), option.value());
                }
                ImGui.endMenu();
            }
        }
    }

    private static final class OptionSubmenusCache<T> {
        private Map<String, T> sourceSnapshot = Map.of();
        private ParsedOptionSubmenus<T> parsed = new ParsedOptionSubmenus<>(List.of(), List.of());
        private boolean initialized;

        private ParsedOptionSubmenus<T> get(Map<String, T> options) {
            if (!initialized || !sourceSnapshot.equals(options)) {
                // Keep a snapshot because the source is exposed as a live, unmodifiable view.
                sourceSnapshot = new LinkedHashMap<>(options);
                parsed = ParsedOptionSubmenus.from(sourceSnapshot);
                initialized = true;
            }
            return parsed;
        }
    }

    private record MenuOption<T>(String name, String label, T value) {}

    private record OptionSubmenu<T>(String name, List<MenuOption<T>> options) {}

    private record ParsedOptionSubmenus<T>(List<MenuOption<T>> directOptions, List<OptionSubmenu<T>> submenus) {
        private static <T> ParsedOptionSubmenus<T> from(Map<String, T> options) {
            var directOptions = new ArrayList<MenuOption<T>>();
            var submenuOptions = new LinkedHashMap<String, List<MenuOption<T>>>();
            for (var option : options.entrySet()) {
                String name = option.getKey();
                int separator = name.indexOf(": ");
                if (separator < 0) {
                    directOptions.add(new MenuOption<>(name, name, option.getValue()));
                    continue;
                }

                String submenu = name.substring(0, separator);
                String label = name.substring(separator + 2);
                submenuOptions.computeIfAbsent(submenu, ignored -> new ArrayList<>())
                    .add(new MenuOption<>(name, label, option.getValue()));
            }

            var submenus = new ArrayList<OptionSubmenu<T>>(submenuOptions.size());
            submenuOptions.forEach((name, children) ->
                submenus.add(new OptionSubmenu<>(name, List.copyOf(children))));
            return new ParsedOptionSubmenus<>(List.copyOf(directOptions), List.copyOf(submenus));
        }
    }

    private static String packetPredicateName(PacketRoutingPredicate predicate) {
        return switch (predicate) {
            case PacketRoutingPredicate.AllPackets ignored -> "All packets";
            case PacketRoutingPredicate.NonResourcePackets ignored -> "Non-resource packets";
            case PacketRoutingPredicate.ByResource byResource -> "By resource: " + byResource.resourceTypes().stream()
                .map(NetworkDataEditMenuRenderer::resourceTypeName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
            case PacketRoutingPredicate.ByType byType -> "By type: " + byType.packetTypes().stream()
                .map(Class::getSimpleName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
            default -> predicate.getClass().getSimpleName();
        };
    }

    private static String resourceTypeName(ResourceType type) {
        var name = type.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static String targetSelectorName(RoutingTargetSelector selector) {
        return switch (selector) {
            case RoutingTargetSelector.AnyTarget ignored -> "Any target";
            case RoutingTargetSelector.Healthy ignored -> "Healthy targets";
            case RoutingTargetSelector.Enabled ignored -> "Enabled targets";
            case RoutingTargetSelector.CloudStorage ignored -> "Cloud storage targets";
            case RoutingTargetSelector.ByStructureType byType ->
                "Targets: " + byType.structureTypes().stream().map(type -> StructureIcons.icon(type) + type.name()).collect(Collectors.joining(", "));
            case RoutingTargetSelector.FromList fromList ->
                "From list (%d selected)".formatted(fromList.targetIds().size());
            default -> selector.getClass().getSimpleName();
        };
    }
}
