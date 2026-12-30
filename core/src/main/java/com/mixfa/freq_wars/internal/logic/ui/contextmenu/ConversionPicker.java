package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.ProcessorLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiSelectableFlags;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.type.ImBoolean;
import imgui.type.ImString;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public final class ConversionPicker {
    public enum ModuleFilter {
        ALL("All"),
        CURRENT("Current module"),
        BASIC("Basic"),
        ADVANCED("Advanced"),
        QUANTUM("Quantum");

        public final String label;

        ModuleFilter(String label) {
            this.label = label;
        }
    }

    public record Action(ResourceConversion conversion, boolean installModuleIfNeeded, boolean clearRecipe) {
        public static final Action NONE = new Action(null, false, false);
    }

    private static final ResourceConversion[] ALL_CONVERSIONS = ResourceConversion.values();
    private static final Map<ResourceConversion, String> SEARCH_INDEX = buildSearchIndex();
    private static final AtomicInteger NEXT_ID = new AtomicInteger();

    private final int pickerId = NEXT_ID.incrementAndGet();
    private final ImString search = new ImString(100);
    private final ImBoolean unlockedOnly = new ImBoolean(false);
    private ModuleFilter moduleFilter = ModuleFilter.ALL;
    private ResourceConversion selected;
    private boolean focusSearch = true;
    private boolean scrollToSelected = true;
    private String inlineError;

    public ConversionPicker(ResourceConversion initialSelection) {
        this.selected = initialSelection;
    }

    public ResourceConversion selected() {
        return selected;
    }

    public void setInlineError(String error) {
        this.inlineError = error;
    }

    public void setSearch(String query) {
        search.set(query == null ? "" : query);
    }

    public void setModuleFilter(ModuleFilter filter) {
        this.moduleFilter = filter == null ? ModuleFilter.ALL : filter;
    }

    public void setUnlockedOnly(boolean value) {
        unlockedOnly.set(value);
    }

    private static Map<ResourceConversion, String> buildSearchIndex() {
        var map = new EnumMap<ResourceConversion, String>(ResourceConversion.class);
        for (var recipe : ALL_CONVERSIONS) {
            var sb = new StringBuilder();
            appendSearchable(sb, recipe.name());
            appendSearchable(sb, ProductionTreeTable.label(recipe));
            appendSearchable(sb, recipe.requiredModule().name());
            appendSearchable(sb, ProductionTreeTable.label(recipe.requiredModule()));
            appendSearchable(sb, shortModuleName(recipe.requiredModule()));
            appendSearchable(sb, recipe.description());
            for (var input : recipe.input().keySet()) {
                appendSearchable(sb, input.name());
                appendSearchable(sb, ProductionTreeTable.label(input));
            }
            for (var output : recipe.output().keySet()) {
                appendSearchable(sb, output.name());
                appendSearchable(sb, ProductionTreeTable.label(output));
            }
            var tech = Technology.required(recipe);
            if (tech != null) appendSearchable(sb, tech.title);
            map.put(recipe, sb.toString());
        }
        return map;
    }

    private static void appendSearchable(StringBuilder sb, String text) {
        if (text == null || text.isEmpty()) return;
        String lower = text.toLowerCase(Locale.ROOT);
        sb.append(lower).append(' ');
        if (lower.indexOf('_') >= 0) sb.append(lower.replace('_', ' ')).append(' ');
    }

    static long scaledAmount(long baseAmount, ProcessorLevel level) {
        return (long) (baseAmount * level.ioMultiplier);
    }

    static double perSecond(long amount, int tickDuration) {
        return amount * (double) GameConstants.TICKS_PER_SECOND / tickDuration;
    }

    static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.005)
            return Long.toString(Math.round(value));
        String formatted = String.format(Locale.ROOT, "%.2f", value);
        if (formatted.endsWith("0")) formatted = formatted.substring(0, formatted.length() - 1);
        return formatted;
    }

    static String formatRate(long amount, int tickDuration) {
        return formatNumber(perSecond(amount, tickDuration)) + "/s";
    }

    static String formatCycle(int tickDuration) {
        return formatNumber(tickDuration / (double) GameConstants.TICKS_PER_SECOND) + "s";
    }

    static String shortModuleName(ProcessingModule module) {
        return switch (module) {
            case BASIC_SYNTHESIS_MODULE -> "Basic";
            case ADVANCED_LOGIC_MODULE -> "Advanced";
            case QUANTUM_DECRYPTOR_MODULE -> "Quantum";
        };
    }

    static boolean isUnlocked(ResourceProcessorComponent processor, ResourceConversion recipe) {
        return processor.research == null || processor.research.unlocked(Technology.required(recipe));
    }

    static boolean matchesQuery(ResourceConversion recipe, String query) {
        if (query == null || query.isBlank()) return true;
        String haystack = SEARCH_INDEX.getOrDefault(recipe, "");
        for (String term : query.strip().toLowerCase(Locale.ROOT).split("\\s+")) {
            String normalized = term.replace('_', ' ');
            if (!haystack.contains(term) && !haystack.contains(normalized)) return false;
        }
        return true;
    }

    static List<ResourceConversion> filteredRecipes(
            ResourceProcessorComponent processor,
            String query,
            ModuleFilter moduleFilter,
            boolean unlockedOnly
    ) {
        var result = new ArrayList<ResourceConversion>(ALL_CONVERSIONS.length);
        for (var recipe : ALL_CONVERSIONS) {
            boolean matchesModule = switch (moduleFilter) {
                case ALL -> true;
                case CURRENT -> recipe.requiredModule() == processor.processingModule;
                case BASIC -> recipe.requiredModule() == ProcessingModule.BASIC_SYNTHESIS_MODULE;
                case ADVANCED -> recipe.requiredModule() == ProcessingModule.ADVANCED_LOGIC_MODULE;
                case QUANTUM -> recipe.requiredModule() == ProcessingModule.QUANTUM_DECRYPTOR_MODULE;
            };
            if (!matchesModule) continue;
            if (unlockedOnly && !isUnlocked(processor, recipe)) continue;
            if (!matchesQuery(recipe, query)) continue;
            result.add(recipe);
        }
        result.sort(Comparator.comparingInt(recipe -> readinessTier(processor, recipe)));
        return result;
    }

    private static int readinessTier(ResourceProcessorComponent processor, ResourceConversion recipe) {
        if (!isUnlocked(processor, recipe)) return 2;
        return recipe.requiredModule() == processor.processingModule ? 0 : 1;
    }

    public Action render(
            ResourceProcessorComponent processor,
            float tableHeight,
            boolean enableKeyboardNav,
            boolean autoFocusSearch
    ) {
        ImGui.pushID(pickerId);
        try {
            return renderContent(processor, tableHeight, enableKeyboardNav, autoFocusSearch);
        } finally {
            ImGui.popID();
        }
    }

    private Action renderContent(
            ResourceProcessorComponent processor,
            float tableHeight,
            boolean enableKeyboardNav,
            boolean autoFocusSearch
    ) {
        boolean filterChanged = renderFilters(processor, autoFocusSearch);
        var visible = filteredRecipes(processor, search.get(), moduleFilter, unlockedOnly.get());

        if (visible.isEmpty()) {
            selected = null;
        } else {
            int selectedIdx = visible.indexOf(selected);
            if (selectedIdx < 0) {
                selectedIdx = 0;
                selected = visible.getFirst();
                scrollToSelected = true;
            }
            if (enableKeyboardNav && Gdx.input != null) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                    selectedIdx = selectedIdx == 0 ? visible.size() - 1 : selectedIdx - 1;
                    selected = visible.get(selectedIdx);
                    scrollToSelected = true;
                    inlineError = null;
                } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
                    selectedIdx = (selectedIdx + 1) % visible.size();
                    selected = visible.get(selectedIdx);
                    scrollToSelected = true;
                    inlineError = null;
                }
            }
        }
        if (filterChanged) scrollToSelected = true;

        Action action = renderTable(processor, visible, tableHeight);
        if (action == Action.NONE) {
            action = renderFooter(processor, enableKeyboardNav);
        }
        return action;
    }

    private boolean renderFilters(ResourceProcessorComponent processor, boolean autoFocusSearch) {
        boolean changed = false;
        if (autoFocusSearch && focusSearch) {
            ImGui.setKeyboardFocusHere();
            focusSearch = false;
        }
        float avail = ImGui.getContentRegionAvailX();
        float searchWidth = Math.max(160f, avail - 195f);
        ImGui.setNextItemWidth(searchWidth);
        if (ImGui.inputTextWithHint("##conversion-search", "Search recipe, input, output, or module", search)) {
            changed = true;
            inlineError = null;
        }
        ImGui.sameLine();
        if (ImGui.button("Clear")) {
            search.set("");
            changed = true;
            inlineError = null;
        }
        ImGui.sameLine();
        if (ImGui.checkbox("Unlocked only", unlockedOnly)) {
            changed = true;
        }

        for (var filter : ModuleFilter.values()) {
            boolean active = moduleFilter == filter;
            if (active) {
                ImGui.pushStyleColor(ImGuiCol.Button, 0, 90, 112, 255);
                ImGui.pushStyleColor(ImGuiCol.ButtonHovered, 0, 110, 136, 255);
            }
            if (ImGui.smallButton(filter.label + "##mod-filter-" + filter.name())) {
                moduleFilter = filter;
                changed = true;
            }
            if (active) ImGui.popStyleColor(2);
            ImGui.sameLine();
        }
        if (processor.level().ioMultiplier != 1f) {
            ImGui.textDisabled("Scaled " + formatNumber(processor.level().ioMultiplier) + "x");
        } else {
            ImGui.newLine();
        }
        return changed;
    }

    private Action renderTable(
            ResourceProcessorComponent processor,
            List<ResourceConversion> visible,
            float tableHeight
    ) {
        Action action = Action.NONE;
        int flags = ImGuiTableFlags.RowBg
                | ImGuiTableFlags.BordersInnerH
                | ImGuiTableFlags.BordersInnerV
                | ImGuiTableFlags.ScrollY
                | ImGuiTableFlags.Resizable
                | ImGuiTableFlags.SizingStretchProp;

        ImGui.pushStyleColor(ImGuiCol.Header, 0, 86, 106, 255);
        ImGui.pushStyleColor(ImGuiCol.HeaderHovered, 0, 60, 76, 255);
        ImGui.pushStyleColor(ImGuiCol.HeaderActive, 0, 108, 132, 255);
        if (ImGui.beginTable("ConversionRecipes", 4, flags, 0, tableHeight)) {
            ImGui.tableSetupColumn("Recipe", ImGuiTableColumnFlags.WidthStretch, 0.27f);
            ImGui.tableSetupColumn("Consumes", ImGuiTableColumnFlags.WidthStretch, 0.38f);
            ImGui.tableSetupColumn("Produces", ImGuiTableColumnFlags.WidthStretch, 0.35f);
            ImGui.tableSetupColumn("Cycle", ImGuiTableColumnFlags.WidthFixed, 56f);
            ImGui.tableSetupScrollFreeze(0, 1);
            ImGui.tableHeadersRow();

            if (visible.isEmpty()) {
                ImGui.tableNextRow();
                ImGui.tableSetColumnIndex(0);
                ImGui.textDisabled("No matching recipes");
            } else {
                float lineStep = ImGui.getTextLineHeightWithSpacing();
                float itemSpacingY = ImGui.getStyle().getItemSpacingY();
                for (var recipe : visible) {
                    boolean unlocked = isUnlocked(processor, recipe);
                    boolean compatible = recipe.requiredModule() == processor.processingModule;
                    boolean isActive = recipe == processor.resourceConversion();
                    boolean isSelected = recipe == selected;
                    Technology requiredTech = Technology.required(recipe);

                    String subtitle = null;
                    if (isActive) subtitle = "Active";
                    else if (!unlocked && requiredTech != null) subtitle = "Research: " + requiredTech.title;
                    else if (!compatible) subtitle = shortModuleName(recipe.requiredModule()) + " module";

                    int col0Lines = subtitle != null ? 2 : 1;
                    int lines = Math.max(col0Lines, Math.max(recipe.input().size(), recipe.output().size()));
                    float rowHeight = lines * lineStep - itemSpacingY;

                    ImGui.tableNextRow();
                    ImGui.pushID(recipe.name());

                    ImGui.tableSetColumnIndex(0);
                    float startX = ImGui.getCursorPosX();
                    float startY = ImGui.getCursorPosY();
                    boolean clicked = ImGui.selectable(
                            "##row",
                            isSelected,
                            ImGuiSelectableFlags.SpanAllColumns | ImGuiSelectableFlags.AllowDoubleClick,
                            0,
                            rowHeight
                    );
                    boolean doubleClicked = clicked && ImGui.isMouseDoubleClicked(0);
                    boolean hovered = ImGui.isItemHovered();

                    if (clicked) {
                        selected = recipe;
                        inlineError = null;
                    }
                    if (doubleClicked && unlocked) {
                        action = new Action(recipe, false, false);
                    }
                    if (isSelected && (scrollToSelected || ImGui.isWindowAppearing())) {
                        ImGui.setScrollHereY();
                        scrollToSelected = false;
                    }
                    if (hovered) {
                        ImGui.beginTooltip();
                        ImGui.pushTextWrapPos(380f);
                        ImGui.textColored(255, 192, 90, 255, ProductionTreeTable.label(recipe));
                        ImGui.textWrapped(recipe.description());
                        ImGui.textDisabled("Module: " + ProductionTreeTable.label(recipe.requiredModule()));
                        if (!unlocked && requiredTech != null)
                            ImGui.textColored(255, 155, 90, 255, "Requires research: " + requiredTech.title);
                        ImGui.popTextWrapPos();
                        ImGui.endTooltip();
                    }

                    ImGui.setCursorPos(startX, startY);
                    if (unlocked && compatible) ImGui.textColored(120, 235, 150, 255, "[+]");
                    else if (unlocked) ImGui.textColored(255, 186, 89, 255, "[M]");
                    else ImGui.textDisabled("[L]");
                    ImGui.sameLine(0, 5);
                    if (unlocked) ImGui.textUnformatted(ProductionTreeTable.label(recipe));
                    else ImGui.textDisabled(ProductionTreeTable.label(recipe));

                    if (subtitle != null) {
                        if (isActive) ImGui.textColored(65, 245, 235, 255, "    " + subtitle);
                        else if (!unlocked) ImGui.textColored(220, 140, 85, 210, "    " + subtitle);
                        else ImGui.textColored(255, 186, 89, 255, "    " + subtitle);
                    }

                    ImGui.tableSetColumnIndex(1);
                    renderResourceColumn(recipe.input(), processor.level(), recipe.tickDuration(), unlocked, true);

                    ImGui.tableSetColumnIndex(2);
                    renderResourceColumn(recipe.output(), processor.level(), recipe.tickDuration(), unlocked, false);

                    ImGui.tableSetColumnIndex(3);
                    String cycle = formatCycle(recipe.tickDuration());
                    if (unlocked) ImGui.textUnformatted(cycle);
                    else ImGui.textDisabled(cycle);

                    ImGui.popID();
                }
            }
            ImGui.endTable();
        }
        ImGui.popStyleColor(3);
        return action;
    }

    private static void renderResourceColumn(
            Map<ResourceType, Long> resources,
            ProcessorLevel level,
            int tickDuration,
            boolean unlocked,
            boolean isInput
    ) {
        for (var type : ResourceType.VALUES) {
            Long base = resources.get(type);
            if (base == null) continue;
            long amount = scaledAmount(base, level);
            String rate = "(" + formatRate(amount, tickDuration) + ")";
            if (!unlocked) {
                ImGui.textDisabled(amount + " " + ProductionTreeTable.label(type) + "  " + rate);
                continue;
            }
            if (isInput) ImGui.textColored(255, 170, 115, 255, Long.toString(amount));
            else ImGui.textColored(120, 235, 165, 255, Long.toString(amount));
            ImGui.sameLine(0, 5);
            ImGui.textUnformatted(ProductionTreeTable.label(type));
            ImGui.sameLine(0, 6);
            ImGui.textDisabled(rate);
        }
    }

    private Action renderFooter(ResourceProcessorComponent processor, boolean enableKeyboardNav) {
        ImGui.separator();
        if (selected == null) {
            if (processor.resourceConversion() != null && ImGui.button("Clear recipe")) {
                return new Action(null, false, true);
            }
            return Action.NONE;
        }

        var requiredTech = Technology.required(selected);
        boolean unlocked = isUnlocked(processor, selected);
        boolean compatible = selected.requiredModule() == processor.processingModule;

        ImGui.textColored(255, 192, 90, 255, ProductionTreeTable.label(selected));
        ImGui.sameLine();
        ImGui.textDisabled("  /  " + formatCycle(selected.tickDuration()) + " cycle");
        ImGui.textWrapped(selected.description());

        if (!unlocked && requiredTech != null) {
            ImGui.textColored(255, 155, 90, 255, "Research " + requiredTech.title + " first");
        } else if (!compatible) {
            ImGui.textColored(255, 186, 89, 255,
                    "Requires " + ProductionTreeTable.label(selected.requiredModule())
                            + "  /  Install cost: " + ProductionTreeTable.amounts(StructurePrice.INSTALL_MODULE.getCosts()));
        }

        if (inlineError != null) {
            ImGui.textColored(255, 110, 95, 255, inlineError);
        }

        boolean enterPressed = enableKeyboardNav && Gdx.input != null && Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        Action action = Action.NONE;

        ImGui.beginDisabled(!unlocked);
        if (compatible || !unlocked) {
            String buttonLabel = enableKeyboardNav ? "Set conversion [Enter]" : "Set conversion";
            if ((ImGui.button(buttonLabel) || enterPressed) && unlocked) {
                action = new Action(selected, false, false);
            }
        } else {
            String installLabel = "Install " + shortModuleName(selected.requiredModule()) + " module & set";
            if (ImGui.button(installLabel)) {
                action = new Action(selected, true, false);
            } else if (enterPressed) {
                action = new Action(selected, false, false);
            }
        }
        ImGui.endDisabled();

        if (processor.resourceConversion() != null) {
            ImGui.sameLine();
            if (ImGui.button("Clear recipe")) {
                action = new Action(null, false, true);
            }
        }
        return action;
    }
}
