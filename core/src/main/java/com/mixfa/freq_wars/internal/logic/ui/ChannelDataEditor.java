package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import imgui.ImGui;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.util.*;

/** ImGui editor for Pub-Sub {@link NetworkStructData.ChannelData} and channel set selectors. */
final class ChannelDataEditor {
    private final ImInt tempInt = new ImInt();
    private final Map<Object, ImString> channelInputs = new WeakHashMap<>();

    private int cachedStatsFrame = -1;
    private Map<String, ChannelStats> cachedStats = Map.of();

    private record ChannelStats(List<String> publishers, List<String> subscribers) {
        int publisherCount() { return publishers.size(); }
        int subscriberCount() { return subscribers.size(); }
    }

    private Map<String, ChannelStats> channelStats() {
        int frame = ImGui.getFrameCount();
        if (frame == cachedStatsFrame) return cachedStats;
        cachedStatsFrame = frame;
        cachedStats = collectChannelStats();
        return cachedStats;
    }

    private static Map<String, ChannelStats> collectChannelStats() {
        var pubs = new TreeMap<String, List<String>>();
        var subs = new TreeMap<String, List<String>>();
        var allChannels = new TreeSet<String>();
        var game = GameCtx.instance();
        if (game != null) {
            for (var struct : game.allStructures()) {
                var channelData = struct.findFirstDataOfClass(NetworkStructData.ChannelData.class);
                if (channelData == null) continue;
                String label = struct instanceof StructureControlImpl impl
                    ? StructureIcons.name(impl)
                    : "#" + struct.id() + " " + struct.name();
                for (String ch : channelData.getPublishChannels()) {
                    allChannels.add(ch);
                    pubs.computeIfAbsent(ch, _ -> new ArrayList<>()).add(label);
                }
                for (String ch : channelData.getSubscribeChannels()) {
                    allChannels.add(ch);
                    subs.computeIfAbsent(ch, _ -> new ArrayList<>()).add(label);
                }
            }
        }
        var result = new LinkedHashMap<String, ChannelStats>();
        for (String ch : allChannels) {
            result.put(ch, new ChannelStats(
                pubs.getOrDefault(ch, List.of()),
                subs.getOrDefault(ch, List.of())
            ));
        }
        return result;
    }

    void render(StructureControlImpl structControl, NetworkStructData.ChannelData channelData) {
        var demandSummary = new StringBuilder();
        for (ResourceType type : ResourceType.VALUES) {
            double rate = NetworkStructData.ResourceData.rateOf(structControl, type);
            if (rate > 0.0) {
                if (!demandSummary.isEmpty()) demandSummary.append(", ");
                demandSummary.append(ProductionTreeTable.label(type))
                    .append(' ')
                    .append(String.format(Locale.ROOT, "%.1f/s", rate));
            }
        }
        if (!demandSummary.isEmpty()) {
            ImGui.textDisabled("Demand: " + demandSummary);
        }

        if (structControl.structureType() == StructureType.DATABASE
            && !channelData.getSubscribeChannels().isEmpty()
            && channelData.getPriority() >= 0
            && structControl.findFirstDataOfClass(NetworkStructData.ResourceData.class) == null) {
            ImGui.textColored(255, 186, 89, 255,
                "Database accepts every resource on subscribed channels. Set Overflow (-10) or add a Resource filter.");
        }

        tempInt.set(channelData.getPriority());
        ImGui.setNextItemWidth(120f);
        if (ImGui.inputInt("Priority", tempInt)) {
            channelData.setPriority(tempInt.get());
        }
        if (ImGui.isItemHovered()) {
            ImGui.setTooltip("Higher priority subscribers receive packets first. Buffer nodes (accepting the same resource they publish on a channel) only forward to strictly higher priority targets.");
        }
        if (ImGui.smallButton("Overflow (-10)")) channelData.setPriority(-10);
        ImGui.sameLine();
        if (ImGui.smallButton("Normal (0)")) channelData.setPriority(0);
        ImGui.sameLine();
        if (ImGui.smallButton("Buffer (10)")) channelData.setPriority(10);
        ImGui.sameLine();
        if (ImGui.smallButton("High (50)")) channelData.setPriority(50);
        ImGui.sameLine();
        if (ImGui.smallButton("Critical (100)")) channelData.setPriority(100);

        ImGui.pushID("pub");
        renderChannelSetEditor("Publish to channels", channelData.getPublishChannels(), channelData.getPublishChannels(), true);
        ImGui.popID();

        ImGui.pushID("sub");
        renderChannelSetEditor("Subscribe to channels", channelData.getSubscribeChannels(), channelData.getSubscribeChannels(), false);
        ImGui.popID();
    }

    void renderChannelSetEditor(String header, Set<String> channels, Object inputKey, boolean isPublish) {
        var input = channelInputs.computeIfAbsent(inputKey, _ -> new ImString(64));
        var stats = channelStats();

        ImGui.separatorText(header);
        if (channels.isEmpty()) {
            ImGui.textDisabled("None");
        } else {
            String toRemove = null;
            int tableFlags = ImGuiTableFlags.RowBg | ImGuiTableFlags.BordersInnerH | ImGuiTableFlags.SizingStretchProp;
            float removeColWidth = NetworkDataEditMenuRenderer.buttonWidth("X") + 8f;
            if (ImGui.beginTable("ChannelsTable", 2, tableFlags)) {
                ImGui.tableSetupColumn("Channel", ImGuiTableColumnFlags.WidthStretch);
                ImGui.tableSetupColumn("Remove", ImGuiTableColumnFlags.WidthFixed, removeColWidth);
                int idx = 0;
                for (String ch : channels) {
                    ImGui.tableNextRow();
                    ImGui.pushID(idx++);
                    var st = stats.get(ch);
                    String label;
                    boolean unmatched = false;
                    if (st == null) {
                        label = "#" + ch;
                    } else {
                        unmatched = isPublish ? st.subscriberCount() == 0 : st.publisherCount() == 0;
                        label = "#" + ch + "  (" + st.publisherCount() + " pub / " + st.subscriberCount() + " sub"
                            + (unmatched ? (isPublish ? ", no subscribers" : ", no publishers") : "") + ")";
                    }
                    ImGui.tableSetColumnIndex(0);
                    ImGui.alignTextToFramePadding();
                    if (unmatched) ImGui.textDisabled(label);
                    else ImGui.textUnformatted(label);
                    if (st != null && ImGui.isItemHovered()) {
                        ImGui.beginTooltip();
                        ImGui.textColored(255, 192, 90, 255, "#" + ch);
                        ImGui.textDisabled("Publishers:");
                        if (st.publishers().isEmpty()) ImGui.textDisabled("  (none)");
                        else st.publishers().forEach(p -> ImGui.textUnformatted("  " + p));
                        ImGui.textDisabled("Subscribers:");
                        if (st.subscribers().isEmpty()) ImGui.textDisabled("  (none)");
                        else st.subscribers().forEach(s -> ImGui.textUnformatted("  " + s));
                        ImGui.endTooltip();
                    }
                    ImGui.tableSetColumnIndex(1);
                    if (ImGui.button("X")) toRemove = ch;
                    if (ImGui.isItemHovered()) ImGui.setTooltip("Remove channel");
                    ImGui.popID();
                }
                ImGui.endTable();
            }
            if (toRemove != null) {
                channels.remove(toRemove);
                cachedStatsFrame = -1;
            }
        }

        ImGui.setNextItemWidth(Math.max(140f, ImGui.getContentRegionAvailX() - (stats.isEmpty() ? 65f : 155f)));
        boolean enterPressed = ImGui.inputTextWithHint("##channel-name", "Channel name (Enter to add)", input, ImGuiInputTextFlags.EnterReturnsTrue);
        ImGui.sameLine();
        boolean addClicked = ImGui.button("Add");
        if (enterPressed || addClicked) {
            String normalized = NetworkStructData.ChannelData.normalizeChannel(input.get());
            if (!normalized.isEmpty()) {
                channels.add(normalized);
                input.set("");
                cachedStatsFrame = -1;
            }
        }
        if (!stats.isEmpty()) {
            ImGui.sameLine();
            if (ImGui.button("Existing...")) ImGui.openPopup("existing-channels-popup");
            if (ImGui.beginPopup("existing-channels-popup")) {
                for (var entry : stats.entrySet()) {
                    String ch = entry.getKey();
                    var st = entry.getValue();
                    String item = "#" + ch + " (" + st.publisherCount() + " pub / " + st.subscriberCount() + " sub)";
                    if (ImGui.menuItem(item, "", channels.contains(ch))) {
                        if (!channels.remove(ch)) channels.add(ch);
                        cachedStatsFrame = -1;
                    }
                }
                ImGui.endPopup();
            }
        }
    }
}
