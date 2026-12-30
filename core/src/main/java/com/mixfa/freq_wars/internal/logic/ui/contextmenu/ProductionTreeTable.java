package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.ui.StructureIcons;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.ui.ResourceIcons;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import imgui.ImGui;
import imgui.type.ImBoolean;
import imgui.type.ImString;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductionTreeTable implements RenderableMenu {
    private static final ResourceConversion[] recipes = ResourceConversion.values();
    private final ImString search = new ImString(100);
    private final ImBoolean windowOpen = new ImBoolean(true);
    private final ArrayDeque<Enum<?>> history = new ArrayDeque<>();
    private Enum<?> selected;
    private int requestedDepth;
    private boolean resetScroll = true;

    public ProductionTreeTable() { this(ResourceType.RAW_TRAFFIC); }

    public ProductionTreeTable(ResourceType resource) { selected = resource; }

    ProductionTreeTable(ResourceConversion recipe) { selected = recipe; }

    public static String label(Enum<?> item) {
        String text = com.mixfa.freq_wars.api.utils.Utils.formatEnumName(item);
        String prefix = switch (item) {
            case ResourceType resource -> ResourceIcons.icon(resource) + " ";
            case StructureType type -> StructureIcons.icon(type) + " ";
            default -> "";
        };
        return prefix + text;
    }

    public static String amounts(Map<ResourceType, Long> items) {
        return items.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(e -> e.getValue() + " " + label(e.getKey())).collect(Collectors.joining(" + "));
    }

    public static boolean matches(Enum<?> item, String query) {
        return item.name().contains(query.strip().replace(' ', '_').toUpperCase(Locale.ROOT));
    }

    private void link(Enum<?> item, String title) {
        if (ImGui.selectable(title, selected == item) && selected != item) {
            history.push(selected);
            selected = item;
            resetScroll = true;
        }
    }

    @Override
    public boolean render() {
        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(940, Gdx.graphics.getWidth() - 24),
                Math.min(620, Gdx.graphics.getHeight() - 24));
        return renderWindow() || EscapeKeyInput.consumePress();
    }

    boolean renderWindow() {
        boolean close = false;
        windowOpen.set(true);
        if (ImGui.begin("Production tree  /  Resources and recipes", windowOpen, imgui.flag.ImGuiWindowFlags.NoCollapse)) {
            ImGui.setNextItemWidth(ImGui.getContentRegionAvailX() * .65f);
            boolean filtered = ImGui.inputTextWithHint("##search", "Search resources, recipes or modules", search);
            ImGui.sameLine();
            if (ImGui.button("Clear")) search.set("");
            ImGui.sameLine();
            if (ImGui.button("Close")) close = true;
            String query = search.get();
            ImGui.beginChild("Index", ImGui.getContentRegionAvailX() * .34f, 0);
            int count = 0;
            if (filtered || ImGui.isWindowAppearing()) ImGui.setScrollY(0);
            ImGui.separatorText("Resources");
            for (var resource : ResourceType.VALUES) {
                if (!matches(resource, query)) continue;
                link(resource, label(resource));
                count++;
            }
            ImGui.separatorText("Recipes");
            for (var recipe : recipes) {
                if (!matches(recipe, query) && !matches(recipe.requiredModule(), query)
                        && recipe.input().keySet().stream().noneMatch(r -> matches(r, query))
                        && recipe.output().keySet().stream().noneMatch(r -> matches(r, query))) continue;
                link(recipe, label(recipe));
                count++;
            }
            if (count == 0) ImGui.textDisabled("No matches");
            ImGui.endChild();
            ImGui.sameLine();
            ImGui.beginChild("Details");
            if (!history.isEmpty() && ImGui.button("Back")) {
                selected = history.pop();
                resetScroll = true;
            }
            if (resetScroll) ImGui.setScrollY(0);
            resetScroll = false;
            ImGui.textColored(255, 192, 90, 255, label(selected));
            ImGui.textDisabled(selected.name());
            if (selected instanceof ResourceType resource) resourcePage(resource);
            else recipePage((ResourceConversion) selected);
            requestedDepth = 0;
            ImGui.endChild();
        }
        ImGui.end();
        return close || !windowOpen.get();
    }

    private void resourcePage(ResourceType resource) {
        ImGui.textWrapped(resource.getDescription());
        ImGui.separatorText("Production tree");
        treeControls();
        ImGui.pushID(resource.name());
        sources(resource, 1, EnumSet.of(resource), 0);
        ImGui.popID();
        ImGui.separatorText("Used in recipes");
        boolean used = false;
        for (var recipe : recipes)
            if (recipe.input().containsKey(resource)) {
                link(recipe, recipe.input().get(resource) + " for " + label(recipe));
                used = true;
            }
        if (!used) ImGui.textDisabled("No further processing");
        for (var price : StructurePrice.values())
            if (price.getCosts().containsKey(resource))
                ImGui.textWrapped(label(price) + "   /   " + price.getCosts().get(resource) + " for construction or upgrades");
        for (var tech : Technology.values())
            if (tech.costPerSecond.containsKey(resource))
                ImGui.textWrapped(tech.title + " research   /   " + tech.costPerSecond.get(resource) + " per second");
        ImGui.separatorText("Operating supplies per 2 seconds");
        boolean consumer = false;
        for (var type : ResourceConsumerComponent.operatingInputs.keySet()) {
            var inputs = ResourceConsumerComponent.operatingInputs.get(type);
            if (!inputs.containsKey(resource)) continue;
            consumer = true;
            ImGui.textWrapped(label(type) + "  /  " + amounts(inputs));
        }
        if (!consumer) ImGui.textDisabled("No defense requires this");
    }

    void showLevels(int levels) {
        requestedDepth = levels;
    }

    private void treeControls() {
        ImGui.textDisabled("Show levels");
        for (int level = 1; level <= 3; level++) {
            ImGui.sameLine();
            if (ImGui.smallButton(String.valueOf(level))) showLevels(level);
        }
        ImGui.textWrapped("Expand an ingredient or select a recipe for details.");
    }

    static long cycles(ResourceConversion recipe, ResourceType resource, long needed) {
        return Math.ceilDiv(needed, recipe.output().get(resource));
    }

    private void sources(ResourceType resource, long needed, EnumSet<ResourceType> path, int levelOffset) {
        if (resource == ResourceType.HARDWARE_SCRAP || resource == ResourceType.RAW_TRAFFIC)
            ImGui.text("Drill near the central core");
        for (var district : District.values())
            if (district.ore == resource)
                ImGui.textWrapped("Drill in " + district.title + " (" + district.x + ", " + district.y
                        + "). Link an outpost to the core for double yield.");
        boolean first = true;
        for (var recipe : recipes) {
            if (!recipe.output().containsKey(resource)) continue;
            if (!first) ImGui.textDisabled("or");
            first = false;
            long runs = cycles(recipe, resource, needed);
            long yield = runs * recipe.output().get(resource);
            ImGui.pushID(recipe.name());
            ImGui.textColored(65, 245, 235, 255, "Makes " + yield);
            ImGui.sameLine();
            link(recipe, label(recipe) + "   /   " + runs + (runs == 1 ? " cycle" : " cycles"));
            if (ImGui.isItemHovered()) ImGui.setTooltip(label(recipe.requiredModule()) + "  /  Open recipe");
            ingredients(recipe, runs, path, levelOffset);
            ImGui.popID();
        }
    }

    private void ingredients(ResourceConversion recipe, long runs, EnumSet<ResourceType> path, int levelOffset) {
        ImGui.indent(12);
        for (var item : ResourceType.VALUES) {
            Long amount = recipe.input().get(item);
            if (amount == null) continue;
            long needed = amount * runs;
            String title = needed + " x  " + label(item);
            if (path.contains(item)) {
                ImGui.textColored(255, 192, 90, 255, title);
                ImGui.textWrapped("Loop - supply this ingredient from another source.");
                continue;
            }
            int level = path.size() + levelOffset;
            if (requestedDepth > 0) ImGui.setNextItemOpen(level < requestedDepth);
            if (ImGui.treeNode(title + "###" + item.name())) {
                float x = ImGui.getCursorScreenPosX() - 9;
                float y = ImGui.getCursorScreenPosY();
                path.add(item);
                sources(item, needed, path, levelOffset);
                path.remove(item);
                ImGui.getWindowDrawList().addLine(x, y, x, ImGui.getCursorScreenPosY() - 4,
                        ImGui.getColorU32(imgui.flag.ImGuiCol.TreeLines));
                ImGui.treePop();
            }
        }
        ImGui.unindent(12);
    }

    private void recipePage(ResourceConversion recipe) {
        var tech = Technology.required(recipe);
        if (tech != null) ImGui.textWrapped("Research   /   " + tech.title);
        ImGui.textWrapped("CPU module  /  " + label(recipe.requiredModule()));
        ImGui.text("Base cycle  " + recipe.tickDuration() / (float) GameConstants.TICKS_PER_SECOND + " s");
        ImGui.textWrapped(recipe.description());
        ImGui.separatorText("Inputs per cycle");
        treeControls();
        ImGui.pushID(recipe.name());
        ingredients(recipe, 1, EnumSet.noneOf(ResourceType.class), 1);
        ImGui.popID();
        ImGui.separatorText("Outputs per cycle");
        recipe.output().forEach((item, amount) -> link(item, amount + "  " + label(item)));
    }
}
