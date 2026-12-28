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
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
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

    @FunctionalInterface
    public interface DataRenderer<T extends NetworkStructData> {
        void render(StructureControlImpl control, T data);
    }

    private final CopypasteBuffer clipboard;
    private final SystemsContainer sc;
    private final Map<Class<? extends NetworkStructData>, DataRenderer<?>> dataRenderers = new LinkedHashMap<>();
    private final OptionSubmenus<Function<StructureControl, PacketRoutingPredicate>>
        packetRoutingPredicateOptionCache = new OptionSubmenus<>();
    private final OptionSubmenus<Function<StructureControl, RoutingTargetSelector>>
        routingTargetSelectorOptionCache = new OptionSubmenus<>();

    public NetworkDataEditMenuRenderer(CopypasteBuffer clipboard, SystemsContainer sc) {
        this.clipboard = clipboard;
        this.sc = sc;
        registerDefaultDataRenderers();
    }

    public <T extends NetworkStructData> void registerDataRenderer(Class<T> type, DataRenderer<T> renderer) {
        dataRenderers.put(type, renderer);
    }

    private void registerDefaultDataRenderers() {
        registerDataRenderer(NetworkStructData.BooleanData.class, (_, booleanData) ->
            ImGui.textDisabled(booleanData.isValue() ? "On" : "Off"));
        registerDataRenderer(NetworkStructData.NumberData.class, (_, numberData) -> {
            if (DefaultImpl.STOCK_LIMIT.equals(numberData.tag()))
                ImGui.textWrapped("Request more when stock falls below this number. Zero accepts unlimited deliveries and stops core refills.");
            selectedDataNumberField.set(numberData.getValue().doubleValue());
            if (ImGui.inputDouble("value", selectedDataNumberField))
                numberData.setValue(selectedDataNumberField.get());
        });
        registerDataRenderer(NetworkStructData.StringData.class, (_, stringData) -> {
            selectedDataStringField.set(stringData.getValue() == null ? "" : stringData.getValue());
            if (ImGui.inputText("value", selectedDataStringField))
                stringData.setValue(selectedDataStringField.get());
        });
        registerDataRenderer(NetworkStructData.ResourceData.class, this::requests);
        registerDataRenderer(NetworkStructData.ConnectionSelectData.class, (structControl, connectionSelectData) -> {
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
            for (var port : structControl.ports().outputs()) {
                if (ImGui.checkbox(Utils.makeImGuiId(StructureIcons.name(port), port.id()), connectionSelectData.isEnabled(port))) {
                    if (selected.contains(port.id())) selected.remove(port.id());
                    else selected.add(port.id());
                }
            }
        });
        registerDataRenderer(NetworkStructData.WorkloadData.class, (_, workloadData) -> {
            ImGui.text("Load: ");
            ImGui.sameLine();
            ImGui.progressBar(workloadData.load());
        });
        registerDataRenderer(NetworkStructData.BalancingData.class, (structControl, balancingData) -> {
            ImGui.textWrapped("Set each port's share from 0 to 1. Unassigned amounts stay here.");
            var table = balancingData.getTable();
            var ports = structControl.ports().outputs();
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
        });
        registerDataRenderer(NetworkStructData.RoutingData.class, (structControl, _) ->
            renderRoutingSettings(structControl.structureComponent(), sc));
    }

    @SuppressWarnings("unchecked")
    private <T extends NetworkStructData> void renderDataBody(StructureControlImpl control, T data) {
        var renderer = (DataRenderer<T>) dataRenderers.get(data.getClass());
        if (renderer != null) renderer.render(control, data);
        else ImGui.textDisabled("Custom data (" + data.getClass().getSimpleName() + ")");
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

                renderDataBody(structControl, data);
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
        var packetsFullMatch = settings.packetsMustMatchFully();
        var targetsFullMatch = settings.targetsMustMatchFully();
        if (ImGui.checkbox("Packets must satisfy all predicates", packetsFullMatch))
            settings.packetsMustMatchFully(!packetsFullMatch);
        if (ImGui.checkbox("Targets must satisfy all selectors", targetsFullMatch))
            settings.targetsMustMatchFully(!targetsFullMatch);
        ImGui.textWrapped("Predicates run from top to bottom; the first non-SKIP result selects routing mode.");
        if (ImGui.button("Add predicate")) ImGui.openPopup("add-packet-routing-predicate");
        if (ImGui.beginPopup("add-packet-routing-predicate")) {
            var creators = sc.structureImplOptions().getPacketRoutingPredicateCreators();
            if (creators.isEmpty()) ImGui.textDisabled("Compile a PacketRoutingPredicate class in Java Scripts first.");
            packetRoutingPredicateOptionCache.render(creators, (name, creator) -> {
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
            boolean editable = predicate instanceof PacketRoutingPredicate.ByType
                || predicate instanceof PacketRoutingPredicate.ByResource;
            if (editable && ImGui.isItemClicked(ImGuiMouseButton.Right)) {
                sc.uiServicesContainer()
                    .settingsWindowManager()
                    .showSettingsWindow(predicateEditor(predicate));
            }
            if (editable) {
                ImGui.sameLine();
                if (ImGui.button("Edit")) {
                    sc.uiServicesContainer()
                        .settingsWindowManager()
                        .showSettingsWindow(predicateEditor(predicate));
                }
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
            routingTargetSelectorOptionCache.render(creators, (name, creator) -> {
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
                        if (ImGui.checkbox(ProductionTreeTable.label(type), enabled))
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

    private static String packetPredicateName(PacketRoutingPredicate predicate) {
        return switch (predicate) {
            case PacketRoutingPredicate.AllPackets ignored -> "All packets";
            case PacketRoutingPredicate.NonResourcePackets ignored -> "Non-resource packets";
            case PacketRoutingPredicate.ByResource byResource -> "By resource: " + byResource.resourceTypes().stream()
                .map(com.mixfa.freq_wars.api.utils.Utils::formatEnumName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
            case PacketRoutingPredicate.ByType byType -> "By type: " + byType.packetTypes().stream()
                .map(Class::getSimpleName)
                .sorted()
                .collect(java.util.stream.Collectors.joining(", "));
            default -> predicate.getClass().getSimpleName();
        };
    }

    private static String targetSelectorName(RoutingTargetSelector selector) {
        return switch (selector) {
            case RoutingTargetSelector.AnyTarget ignored -> "Any target";
            case RoutingTargetSelector.Healthy ignored -> "Healthy targets";
            case RoutingTargetSelector.Enabled ignored -> "Enabled targets";
            case RoutingTargetSelector.CloudStorage ignored -> "Cloud storage targets";
            case RoutingTargetSelector.ByStructureType byType ->
                "Targets: " + byType.structureTypes().stream().map(ProductionTreeTable::label).collect(Collectors.joining(", "));
            case RoutingTargetSelector.FromList fromList ->
                "From list (%d selected)".formatted(fromList.targetIds().size());
            default -> selector.getClass().getSimpleName();
        };
    }
}
