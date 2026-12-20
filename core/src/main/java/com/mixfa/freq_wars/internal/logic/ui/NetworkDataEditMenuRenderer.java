package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.nsdata.Copyable;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.shared.CopypasteBuffer;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.type.ImDouble;
import imgui.type.ImFloat;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

    public NetworkDataEditMenuRenderer(CopypasteBuffer clipboard) {
        this.clipboard = clipboard;
    }

    public void render(StructureControlImpl structControl) {
        ImGui.separatorText("Data");
        ImGui.textDisabled("Class:");
        ImGui.textDisabled(StructureComponent.mapper.get(structControl.entity).impl.getClass().getName());

        ImGui.inputText("New data object name", newDataNameField);
        ImGui.inputText("New data object tag", newDataTagField);
        ImGui.combo("Data object type", newDataType, dataTypeNames);
        if (ImGui.button("Add data object")) {
            var type = dataTypes[newDataType.get()];
            var tag = newDataTagField.get();
            var nsData = type.creator.apply(newDataNameField.get(), tag.isBlank() ? null : tag, structControl.id());

            structControl.data().add(nsData);
        }

        int i = -1;
        for (NetworkStructData data : structControl.data()) {
            ++i;
            if (ImGui.treeNode(Utils.makeImGuiId(data.name(), i))) {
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
                        if (ImGui.checkbox("value", booleanData.isValue()))
                            booleanData.setValue(!booleanData.isValue());
                    }
                    case NetworkStructData.NumberData numberData -> {
                        selectedDataNumberField.set(numberData.getValue().doubleValue());
                        if (ImGui.inputDouble("value", selectedDataNumberField))
                            numberData.setValue(selectedDataNumberField.get());
                    }
                    case NetworkStructData.StringData stringData -> {
                        selectedDataStringField.set(stringData.getValue());
                        if (ImGui.inputText("value", selectedDataStringField))
                            stringData.setValue(selectedDataStringField.get());
                    }
                    case NetworkStructData.ResourceData resourcedata -> {
                        ImGui.text("Consuming resources:");

                        for (ResourceType value : ResourceType.VALUES) {
                            if (ImGui.checkbox(value.name(), resourcedata.getResourceTypes().contains(value))) {
                                if (resourcedata.getResourceTypes().contains(value))
                                    resourcedata.getResourceTypes().remove(value);
                                else
                                    resourcedata.getResourceTypes().add(value);
                            }
                        }
                    }
                    case NetworkStructData.ConnectionSelectData connectionSelectData -> {
                        var isInverted = connectionSelectData.isInverted();
                        if (ImGui.checkbox("Invert", isInverted))
                            connectionSelectData.setInverted(!isInverted);

                        ImGui.text(Utils.makeEnabledNodesString(isInverted));
                        for (var port : structControl.ports()) {
                            var contains = connectionSelectData.getSelectedConnections().contains(port.id());
                            if (ImGui.checkbox(port.name(), contains))
                                if (contains)
                                    connectionSelectData.getSelectedConnections().remove(port.id());
                                else
                                    connectionSelectData.getSelectedConnections().add(port.id());
                        }
                    }
                    case NetworkStructData.WorkloadData workloadData -> {
                        ImGui.text("Load: ");
                        ImGui.sameLine();
                        ImGui.progressBar(workloadData.load());
                    }
                    case NetworkStructData.BalancingData balancingData -> {
                        var table = balancingData.getTable();
                        var ports = structControl.ports();
                        for (var entry : table.entrySet()) {
                            var resourceType = entry.getKey();
                            var balanceMap = entry.getValue();

                            if (ImGui.treeNode(resourceType.name())) {
                                for (var port : ports) {
                                    var key = port.id();
                                    var value = balanceMap.getOrDefault(key, 0.f);

                                    tempFloat.set(value);
                                    if (ImGui.inputFloat(Utils.makeImGuiId(port.name(), key), tempFloat))
                                        balanceMap.put(port.id(), tempFloat.get());
                                    ImGui.sameLine();
                                    if (ImGui.button(Utils.makeImGuiId("Delete", key)))
                                        balanceMap.delete(key);
                                }

                                ImGui.treePop();
                            }
                        }
                    }
                    default -> ImGui.text("Undefined");
                }
                ImGui.treePop();
            }
        }

        if (!dataToDelete.isEmpty()) {
            dataToDelete.forEach(structControl.data()::remove);
            dataToDelete.clear();
        }
    }
}