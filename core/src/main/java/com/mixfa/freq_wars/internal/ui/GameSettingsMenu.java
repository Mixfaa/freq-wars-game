package com.mixfa.freq_wars.internal.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.logic.ui.UiTheme;
import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.RenderableMenu;
import com.mixfa.freq_wars.internal.settings.GameSettings;
import imgui.ImGui;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiSelectableFlags;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public class GameSettingsMenu implements RenderableMenu {
    private static final String[] SWATCH_LABELS = {"Window", "Frame", "Border", "Accent", "Text"};

    private final GameSettings settings;
    private final ImBoolean windowOpen = new ImBoolean(true);
    private final ImBoolean previewToggle = new ImBoolean(true);
    private final float[] previewLevel = new float[]{68f};

    public GameSettingsMenu(GameSettings settings) {
        this.settings = settings;
    }

    @Override
    public boolean render() {
        float screenWidth = Gdx.graphics != null ? Gdx.graphics.getWidth() : ImGui.getIO().getDisplaySizeX();
        float screenHeight = Gdx.graphics != null ? Gdx.graphics.getHeight() : ImGui.getIO().getDisplaySizeY();
        if (Gdx.graphics != null) {
            UiUtils.setNextWindowPosCenter();
        } else {
            ImGui.setNextWindowPos(screenWidth / 2f, screenHeight / 2f, ImGuiCond.Appearing, 0.5f, 0.5f);
        }
        ImGui.setNextWindowSize(
            Math.min(720f, Math.max(420f, screenWidth - 24f)),
            Math.min(460f, Math.max(300f, screenHeight - 24f)),
            ImGuiCond.Appearing
        );
        return renderWindow() || (Gdx.input != null && EscapeKeyInput.consumePress());
    }

    boolean renderWindow() {
        boolean close = false;
        windowOpen.set(true);

        if (ImGui.begin("Game Settings", windowOpen, ImGuiWindowFlags.NoCollapse)) {
            float footerHeight = ImGui.getFrameHeightWithSpacing() + 10f;
            float contentHeight = Math.max(120f, ImGui.getContentRegionAvailY() - footerHeight);

            if (ImGui.beginChild("SettingsTabsArea", 0f, contentHeight)) {
                if (ImGui.beginTabBar("GameSettingsTabs")) {
                    if (ImGui.beginTabItem("Appearance")) {
                        renderAppearanceTab();
                        ImGui.endTabItem();
                    }
                    ImGui.endTabBar();
                }
            }
            ImGui.endChild();

            ImGui.separator();
            boolean isDefault = settings.theme() == UiTheme.CYBER;
            ImGui.beginDisabled(isDefault);
            if (ImGui.button("Reset to default")) {
                settings.resetToDefaults();
                settings.apply();
            }
            ImGui.endDisabled();
            ImGui.sameLine();
            if (ImGui.button("Close [Esc]")) {
                close = true;
            }
        }
        ImGui.end();

        return close || !windowOpen.get();
    }

    private void renderAppearanceTab() {
        float availWidth = ImGui.getContentRegionAvailX();
        float listWidth = Math.clamp(availWidth * 0.44f, 245f, 300f);

        if (ImGui.beginChild("ThemeListPane", listWidth, 0f, ImGuiChildFlags.Borders)) {
            ImGui.separatorText("UI Theme");
            var current = settings.theme();
            ImGui.pushStyleVar(ImGuiStyleVar.SelectableTextAlign, 0f, 0.5f);
            for (var theme : UiTheme.values()) {
                renderThemeOption(theme, theme == current);
            }
            ImGui.popStyleVar();
        }
        ImGui.endChild();

        ImGui.sameLine();

        if (ImGui.beginChild("ThemePreviewPane", 0f, 0f, ImGuiChildFlags.Borders)) {
            renderThemePreview(settings.theme());
        }
        ImGui.endChild();
    }

    private void renderThemeOption(UiTheme theme, boolean selected) {
        float rowHeight = ImGui.getTextLineHeightWithSpacing() + 8f;
        if (ImGui.selectable(theme.displayName() + "###theme-" + theme.id(), selected, ImGuiSelectableFlags.None, 0f, rowHeight)) {
            selectTheme(theme);
        }

        float minY = ImGui.getItemRectMinY();
        float maxX = ImGui.getItemRectMaxX();
        float maxY = ImGui.getItemRectMaxY();
        drawInlineSwatches(theme, maxX, minY, maxY);
    }

    private void drawInlineSwatches(UiTheme theme, float rightX, float topY, float bottomY) {
        int[] swatches = theme.previewSwatchesRgb();
        float size = 11f;
        float gap = 3f;
        int count = 4; // windowBg, frameBg, border, accent
        float totalWidth = count * size + (count - 1) * gap;
        float startX = rightX - totalWidth - 6f;
        float centerY = (topY + bottomY) * 0.5f;
        float y0 = centerY - size * 0.5f;
        float y1 = y0 + size;
        var draw = ImGui.getWindowDrawList();
        int outline = ImGui.getColorU32(ImGuiCol.Border);

        for (int i = 0; i < count; i++) {
            float x0 = startX + i * (size + gap);
            float x1 = x0 + size;
            draw.addRectFilled(x0, y0, x1, y1, UiTheme.rgbToImU32(swatches[i]), 2f);
            draw.addRect(x0, y0, x1, y1, outline, 2f);
        }
    }

    private void renderThemePreview(UiTheme theme) {
        ImGui.separatorText(theme.displayName());
        ImGui.textWrapped(theme.description());
        ImGui.spacing();

        ImGui.textDisabled("Palette");
        int[] swatches = theme.previewSwatchesRgb();
        float chipWidth = Math.max(32f, (ImGui.getContentRegionAvailX() - 4f * 6f) / swatches.length);
        float chipHeight = 20f;
        var draw = ImGui.getWindowDrawList();
        int outline = ImGui.getColorU32(ImGuiCol.Border);

        for (int i = 0; i < swatches.length; i++) {
            if (i > 0) ImGui.sameLine(0f, 6f);
            ImGui.invisibleButton("##swatch-" + i, chipWidth, chipHeight);
            float x0 = ImGui.getItemRectMinX();
            float y0 = ImGui.getItemRectMinY();
            float x1 = ImGui.getItemRectMaxX();
            float y1 = ImGui.getItemRectMaxY();
            draw.addRectFilled(x0, y0, x1, y1, UiTheme.rgbToImU32(swatches[i]), 3f);
            draw.addRect(x0, y0, x1, y1, outline, 3f);
            if (ImGui.isItemHovered()) {
                ImGui.setTooltip(SWATCH_LABELS[i] + String.format("   #%06X", swatches[i] & 0xFFFFFF));
            }
        }

        ImGui.spacing();
        ImGui.separatorText("Live Preview");
        ImGui.checkbox("Highlight active controls", previewToggle);
        ImGui.setNextItemWidth(-1f);
        ImGui.sliderFloat("##preview-level", previewLevel, 0f, 100f, "Signal   %.0f%%");
        ImGui.progressBar(previewLevel[0] / 100f, -1f, 18f);
        ImGui.spacing();
        ImGui.button("Sample action");
        ImGui.sameLine();
        ImGui.beginDisabled(true);
        ImGui.button("Disabled");
        ImGui.endDisabled();
        ImGui.textDisabled("Theme changes apply immediately and are saved automatically.");
    }

    private void selectTheme(UiTheme theme) {
        settings.setTheme(theme);
        settings.apply();
    }
}
