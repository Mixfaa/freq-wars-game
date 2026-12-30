package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.nsdata.Copyable;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.type.ImDouble;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.util.*;
import java.util.stream.Collectors;

public final class NetworkDataEditMenuRenderer {
    private final ImDouble selectedDataNumberField = new ImDouble();
    private final ImString selectedDataStringField = new ImString(256);
    private final ImString newDataNameField = new ImString(64);
    private final ImString newDataTagField = new ImString(64);
    private final ImInt newDataType = new ImInt(0);
    private static final NetworkStructData.DataType[] dataTypes = NetworkStructData.DataType.values();
    private static final String[] dataTypeNames = Arrays.stream(dataTypes).map(Enum::name).toArray(String[]::new);

    private final List<NetworkStructData> dataToDelete = new ArrayList<>();
    private final ImFloat tempFloat = new ImFloat();
    private final Map<NetworkStructData, ImString> filters = new WeakHashMap<>();

    @FunctionalInterface
    public interface DataRenderer<T extends NetworkStructData> {
        void render(StructureControlImpl control, T data);
    }

    private final CopypasteBuffer clipboard;
    private final ChannelDataEditor channelEditor = new ChannelDataEditor();
    private final RoutingSettingsEditor routingEditor;
    private final Map<Class<? extends NetworkStructData>, DataRenderer<?>> dataRenderers = new LinkedHashMap<>();

    public NetworkDataEditMenuRenderer(CopypasteBuffer clipboard, SystemsContainer sc) {
        this.clipboard = clipboard;
        this.routingEditor = new RoutingSettingsEditor(sc, channelEditor);
        registerDefaultDataRenderers();
    }

    public <T extends NetworkStructData> void registerDataRenderer(Class<T> type, DataRenderer<T> renderer) {
        dataRenderers.put(type, renderer);
    }

    private void registerDefaultDataRenderers() {
        registerDataRenderer(NetworkStructData.BooleanData.class, (_, booleanData) -> {
            if (ImGui.checkbox("##toggle" + booleanData.name(), booleanData.isValue()))
                booleanData.setValue(!booleanData.isValue());
            ImGui.sameLine();
            ImGui.textDisabled(booleanData.isValue() ? "On" : "Off");
        });
        registerDataRenderer(NetworkStructData.NumberData.class, (_, numberData) -> {
            selectedDataNumberField.set(numberData.getValue().doubleValue());
            ImGui.setNextItemWidth(-1);
            if (ImGui.inputDouble("##value", selectedDataNumberField, 0, 0, "%.6g"))
                numberData.setValue(selectedDataNumberField.get());
        });
        registerDataRenderer(NetworkStructData.StringData.class, (_, stringData) -> {
            selectedDataStringField.set(stringData.getValue() == null ? "" : stringData.getValue());
            ImGui.setNextItemWidth(-1);
            if (ImGui.inputText("##value", selectedDataStringField))
                stringData.setValue(selectedDataStringField.get());
        });
        registerDataRenderer(NetworkStructData.ResourceData.class, this::renderResourceData);
        registerDataRenderer(NetworkStructData.ConnectionSelectData.class, this::renderConnectionSelectData);
        registerDataRenderer(NetworkStructData.WorkloadData.class, (_, workloadData) -> {
            float load = GameCtx.instance() == null ? 0f : workloadData.load();
            ImGui.progressBar(load, -1, 0);
        });
        registerDataRenderer(NetworkStructData.BalancingData.class, this::renderBalancingData);
        registerDataRenderer(NetworkStructData.RoutingData.class, routingEditor::render);
        registerDataRenderer(NetworkStructData.ChannelData.class, channelEditor::render);
    }

    private void renderConnectionSelectData(StructureControlImpl structControl,
                                            NetworkStructData.ConnectionSelectData connectionSelectData) {
        if (ImGui.button("Enable all")) {
            connectionSelectData.getSelectedConnections().clear();
            connectionSelectData.setInverted(true);
        }
        ImGui.sameLine();
        if (ImGui.button("Disable all")) {
            connectionSelectData.getSelectedConnections().clear();
            connectionSelectData.setInverted(false);
        }
        ImGui.sameLine();
        ImGui.textDisabled(connectionSelectData.isInverted()
            ? "New links start enabled" : "New links start disabled");
        var selected = connectionSelectData.getSelectedConnections();
        var outputs = structControl.ports().outputs();
        if (outputs.isEmpty()) {
            ImGui.textDisabled("No outgoing connections.");
            return;
        }
        for (var port : outputs) {
            if (ImGui.checkbox(Utils.makeImGuiId(StructureIcons.name(port), port.id()), connectionSelectData.isEnabled(port))) {
                if (selected.contains(port.id())) selected.remove(port.id());
                else selected.add(port.id());
            }
        }
    }

    private void renderBalancingData(StructureControlImpl structControl, NetworkStructData.BalancingData balancingData) {
        ImGui.textWrapped("Set each port's share from 0 to 1. Unassigned amounts stay here.");
        var table = balancingData.getTable();
        var ports = structControl.ports().outputs();
        String query = filter(balancingData);
        if (ports.isEmpty()) {
            ImGui.textDisabled("Connect an output port to assign shares.");
            return;
        }
        int flags = ImGuiTableFlags.RowBg | ImGuiTableFlags.BordersInnerH | ImGuiTableFlags.SizingStretchProp;
        if (ImGui.beginTable("BalancingShares", 3, flags)) {
            ImGui.tableSetupColumn("Resource", ImGuiTableColumnFlags.WidthStretch, 0.34f);
            ImGui.tableSetupColumn("Output port", ImGuiTableColumnFlags.WidthStretch, 0.38f);
            ImGui.tableSetupColumn("Share", ImGuiTableColumnFlags.WidthStretch, 0.28f);
            ImGui.tableHeadersRow();
            for (var entry : table.entrySet()) {
                if (!ProductionTreeTable.matches(entry.getKey(), query)) continue;
                var resourceType = entry.getKey();
                var balanceMap = entry.getValue();
                boolean first = true;
                for (var port : ports) {
                    int key = port.id();
                    float value = balanceMap.getOrDefault(key, 0f);
                    ImGui.tableNextRow();
                    ImGui.pushID(resourceType.ordinal() * 10000 + key);
                    ImGui.tableSetColumnIndex(0);
                    if (first) {
                        ImGui.textUnformatted(ProductionTreeTable.label(resourceType));
                        first = false;
                    }
                    ImGui.tableSetColumnIndex(1);
                    ImGui.textUnformatted(StructureIcons.name(port));
                    ImGui.tableSetColumnIndex(2);
                    tempFloat.set(value);
                    ImGui.setNextItemWidth(Math.max(70f, ImGui.getContentRegionAvailX() - 32f));
                    if (ImGui.inputFloat("##share", tempFloat))
                        balanceMap.put(key, Math.clamp(tempFloat.get(), 0f, 1f));
                    ImGui.sameLine();
                    if (ImGui.smallButton("X")) balanceMap.delete(key);
                    ImGui.popID();
                }
            }
            ImGui.endTable();
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends NetworkStructData> void renderDataBody(StructureControlImpl control, T data) {
        var renderer = (DataRenderer<T>) dataRenderers.get(data.getClass());
        if (renderer != null) renderer.render(control, data);
        else ImGui.textDisabled("Custom data (" + data.getClass().getSimpleName() + ")");
    }

    private String filter(NetworkStructData data) {
        var field = filters.computeIfAbsent(data, _ -> new ImString(80));
        ImGui.setNextItemWidth(Math.max(140f, ImGui.getContentRegionAvailX() - 68f));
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
        if (ImGui.isItemHovered())
            ImGui.setTooltip("Replace selection with " + ProductionTreeTable.amounts(inputs));
    }

    private void renderResourceData(StructureControlImpl node, NetworkStructData.ResourceData data) {
        var selected = data.getResourceTypes();
        var consumer = ResourceConsumerComponent.mapper.get(node.entity);
        var processor = ResourceProcessorComponent.mapper.get(node.entity);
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
        ImGui.sameLine();
        ImGui.textDisabled(selected.isEmpty() ? "Nothing requested" : selected.size() + " selected");

        if (!selected.isEmpty()) {
            ImGui.textWrapped(selected.stream().sorted()
                .map(ProductionTreeTable::label).collect(Collectors.joining(", ")));
        }

        String query = filter(data);
        if (ImGui.beginTable("ResourceChoices", 2, ImGuiTableFlags.SizingStretchSame)) {
            for (var type : ResourceType.VALUES) {
                if (!ProductionTreeTable.matches(type, query)) continue;
                ImGui.tableNextColumn();
                if (ImGui.checkbox(ProductionTreeTable.label(type), selected.contains(type))) {
                    if (!selected.remove(type)) selected.add(type);
                }
            }
            ImGui.endTable();
        }
    }

    static boolean isInlineData(NetworkStructData data) {
        return data instanceof NetworkStructData.BooleanData
            || data instanceof NetworkStructData.NumberData
            || data instanceof NetworkStructData.StringData
            || data instanceof NetworkStructData.WorkloadData;
    }

    static String tabTitle(NetworkStructData data) {
        return switch (data) {
            case NetworkStructData.ChannelData c -> "Pub-Sub (" + c.getPublishChannels().size()
                + "/" + c.getSubscribeChannels().size() + " p:" + c.getPriority() + ")";
            case NetworkStructData.RoutingData r -> {
                var s = r.getRoutingSettings();
                yield "Routing (" + s.predicates().size() + "p/" + s.targetSelectors().size() + "s)";
            }
            case NetworkStructData.ResourceData r -> {
                String base = DefaultImpl.RECIPE_INPUTS.equals(r.tag()) ? "Requested" : data.name();
                yield base + " (" + r.getResourceTypes().size() + ")";
            }
            case NetworkStructData.ConnectionSelectData _ -> "Output ports";
            case NetworkStructData.BalancingData _ -> "Balancing";
            default -> data.name();
        };
    }

    static float buttonWidth(String label) {
        return ImGui.calcTextSizeX(label) + ImGui.getStyle().getFramePaddingX() * 2f;
    }

    private static String inlineTooltip(NetworkStructData data) {
        if (DefaultImpl.STOCK_LIMIT.equals(data.tag())) {
            return "Request more when stock falls below this number. Zero accepts unlimited deliveries and stops core refills.";
        }
        if (DefaultImpl.BATCH.equals(data.tag())) {
            return "Buffer resources locally until at least this amount is ready to ship (0 = send immediately).";
        }
        return data.tag() == null ? "Custom data" : "Tag: " + data.tag();
    }

    public void render(StructureControlImpl structControl) {
        ImGui.separatorText("Node data");
        ImGui.pushID(structControl.id());
        var structure = StructureComponent.mapper.get(structControl.entity);
        if (structure != null) {
            ImGui.textDisabled(DefaultImpl.displayName(structure.impl));
        }

        renderQuickAddToolbar(structControl);

        var inlineEntries = new ArrayList<Map.Entry<Integer, NetworkStructData>>();
        var sectionEntries = new ArrayList<Map.Entry<Integer, NetworkStructData>>();
        int dataIdx = 0;
        for (var data : structControl.data()) {
            if (isInlineData(data)) inlineEntries.add(Map.entry(dataIdx, data));
            else sectionEntries.add(Map.entry(dataIdx, data));
            dataIdx++;
        }

        if (!inlineEntries.isEmpty()) {
            renderInlineTable(structControl, inlineEntries);
        }

        if (!sectionEntries.isEmpty()) {
            ImGui.spacing();
            if (ImGui.beginTabBar("NodeDataSections")) {
                for (var entry : sectionEntries) {
                    int idx = entry.getKey();
                    var data = entry.getValue();
                    if (ImGui.beginTabItem(tabTitle(data) + "###data-tab-" + idx)) {
                        ImGui.pushID(idx);
                        renderSectionHeader(data);
                        renderDataBody(structControl, data);
                        ImGui.popID();
                        ImGui.endTabItem();
                    }
                }
                ImGui.endTabBar();
            }
        } else if (inlineEntries.isEmpty()) {
            ImGui.textDisabled("No data attached to this node.");
        }

        if (!dataToDelete.isEmpty()) {
            dataToDelete.forEach(structControl.data()::remove);
            dataToDelete.clear();
        }
        ImGui.popID();
    }

    private void renderQuickAddToolbar(StructureControlImpl structControl) {
        boolean hasChannelData = structControl.findFirstDataOfClass(NetworkStructData.ChannelData.class) != null;
        boolean hasRoutingData = structControl.findFirstDataOfClass(NetworkStructData.RoutingData.class) != null;
        boolean hasResourceData = structControl.findFirstDataOfClass(NetworkStructData.ResourceData.class) != null;
        boolean hasBatchData = structControl.findFirstDataOfClass(NetworkStructData.NumberData.class, DefaultImpl.BATCH) != null;

        boolean anyShown = false;
        if (!hasChannelData) {
            if (ImGui.smallButton("+ Pub-Sub")) {
                structControl.data().add(new NetworkStructData.ChannelData("Pub-Sub channels", DefaultImpl.CHANNEL_BUS));
            }
            if (ImGui.isItemHovered()) {
                ImGui.setTooltip("Subscribe this node to channels or publish packets over the Pub-Sub bus.");
            }
            anyShown = true;
        }
        if (!hasResourceData) {
            if (anyShown) ImGui.sameLine();
            if (ImGui.smallButton("+ Resource filter")) {
                structControl.data().add(new NetworkStructData.ResourceData("Accepted resources", DefaultImpl.RECIPE_INPUTS));
                DefaultImpl.addSupplySettings(structControl);
            }
            if (ImGui.isItemHovered()) {
                ImGui.setTooltip("Choose specific resources this node accepts/requests (e.g. store only Coils in a Database).");
            }
            anyShown = true;
        }
        if (hasRoutingData && !hasBatchData) {
            if (anyShown) ImGui.sameLine();
            if (ImGui.smallButton("+ Batch size")) {
                structControl.data().add(new NetworkStructData.NumberData("Minimum shipment (0 = send immediately)", DefaultImpl.BATCH));
            }
            if (ImGui.isItemHovered()) {
                ImGui.setTooltip("Buffer resources locally until at least this amount is ready to ship.");
            }
            anyShown = true;
        }
        if (anyShown) ImGui.sameLine();
        if (ImGui.smallButton("+ Custom data...")) {
            ImGui.openPopup("add-custom-data-popup");
        }

        if (ImGui.beginPopup("add-custom-data-popup")) {
            ImGui.separatorText("Add custom data");
            ImGui.inputTextWithHint("Name", "Setting name", newDataNameField);
            ImGui.inputTextWithHint("Tag", "Optional tag", newDataTagField);
            ImGui.combo("Type", newDataType, dataTypeNames);
            if (ImGui.button("Add")) {
                var type = dataTypes[newDataType.get()];
                var tag = newDataTagField.get();
                var name = newDataNameField.get().isBlank() ? type.name() : newDataNameField.get();
                var nsData = type.creator.apply(name, tag.isBlank() ? null : tag, structControl.id());
                structControl.data().add(nsData);
                newDataNameField.set("");
                newDataTagField.set("");
                ImGui.closeCurrentPopup();
            }
            ImGui.endPopup();
        }
    }

    private void renderInlineTable(
        StructureControlImpl structControl,
        List<Map.Entry<Integer, NetworkStructData>> inlineEntries
    ) {
        int tableFlags = ImGuiTableFlags.RowBg | ImGuiTableFlags.BordersInnerH | ImGuiTableFlags.SizingStretchProp;
        if (!ImGui.beginTable("InlineNodeData", 3, tableFlags)) return;
        float padX = ImGui.getStyle().getFramePaddingX() * 2f;
        float actionsWidth = ImGui.calcTextSizeX("Copy") + padX
            + ImGui.calcTextSizeX("Paste") + padX
            + ImGui.calcTextSizeX("X") + padX
            + 16f;
        ImGui.tableSetupColumn("Setting", ImGuiTableColumnFlags.WidthStretch, 0.48f);
        ImGui.tableSetupColumn("Value", ImGuiTableColumnFlags.WidthStretch, 0.52f);
        ImGui.tableSetupColumn("Actions", ImGuiTableColumnFlags.WidthFixed, actionsWidth);

        for (var entry : inlineEntries) {
            int idx = entry.getKey();
            var data = entry.getValue();
            ImGui.tableNextRow();
            ImGui.pushID(idx);

            ImGui.tableSetColumnIndex(0);
            ImGui.alignTextToFramePadding();
            ImGui.textUnformatted(data.name());
            if (ImGui.isItemHovered()) ImGui.setTooltip(inlineTooltip(data));

            ImGui.tableSetColumnIndex(1);
            renderDataBody(structControl, data);

            ImGui.tableSetColumnIndex(2);
            if (data instanceof Copyable<?> copyable && clipboard != null) {
                clipboard.renderCopy(copyable);
                ImGui.sameLine(0, 4);
                clipboard.renderPaste(copyable);
                ImGui.sameLine(0, 4);
            }
            if (ImGui.button("X")) dataToDelete.add(data);
            if (ImGui.isItemHovered()) ImGui.setTooltip("Delete setting");

            ImGui.popID();
        }
        ImGui.endTable();
    }

    private void renderSectionHeader(NetworkStructData data) {
        ImGui.alignTextToFramePadding();
        ImGui.textColored(255, 192, 90, 255, data.name());
        float titleWidth = ImGui.calcTextSizeX(data.name());
        if (data.tag() != null) {
            String tagText = "(" + data.tag() + ")";
            ImGui.sameLine();
            ImGui.textDisabled(tagText);
            titleWidth += ImGui.calcTextSizeX(tagText) + ImGui.getStyle().getItemSpacingX();
        }
        float buttonsWidth = buttonWidth("Delete") + 8f;
        if (data instanceof Copyable<?> && clipboard != null) {
            buttonsWidth += buttonWidth("Copy") + buttonWidth("Paste") + ImGui.getStyle().getItemSpacingX() * 2f;
        }
        if (ImGui.getContentRegionAvailX() >= titleWidth + buttonsWidth + 16f) {
            ImGui.sameLine();
        }
        if (data instanceof Copyable<?> copyable && clipboard != null) {
            clipboard.renderCopy(copyable);
            ImGui.sameLine();
            clipboard.renderPaste(copyable);
            ImGui.sameLine();
        }
        if (ImGui.button("Delete")) dataToDelete.add(data);
        ImGui.separator();
    }
}
