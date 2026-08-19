package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.type.ImDouble;
import imgui.type.ImString;

public final class NetworkDataEditMenuRenderer {
    private static final ImDouble selectedDataNumberField = new ImDouble();
    private static final ImString selectedDataStringField = new ImString();

    public static void render(StructureControlImpl structControl) {
        ImGui.separatorText("Data");
        ImGui.textDisabled("Class:");
        ImGui.textDisabled(StructureComponent.mapper.get(structControl.entity).impl.getClass().getName());
        for (NetworkStructData data : structControl.data()) {
            if (ImGui.treeNode(data.name())) {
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
                        ImGui.text(String.valueOf(workloadData.load()));
                    }
                    default -> ImGui.text("Undefined");
                }
                ImGui.treePop();
            }
        }

        if (ImGui.treeNode("Packet handlers")) {

            ImGui.text("Packet handlers:");
            var onTokenReceived = structControl.onTokenReceived();
            var iter = onTokenReceived.entrySet().iterator();
            while (iter.hasNext()) {
                var entry = iter.next();

                var handler = entry.getKey();
                var isEnabled = entry.getValue();
                if (ImGui.checkbox(Utils.makeImGuiId(entry.getKey().getClass().descriptorString(), handler.hashCode()), isEnabled)) {
                    onTokenReceived.put(handler, !isEnabled);
                }
                ImGui.sameLine();
                if (ImGui.button(Utils.makeImGuiId("remove", entry.hashCode())))
                    iter.remove();
            }

            ImGui.treePop();
        }

    }
}