package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.RoutingObserver;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import imgui.ImGui;
import imgui.extension.texteditor.TextEditor;
import imgui.extension.texteditor.TextEditorCursorPosition;
import imgui.extension.texteditor.TextEditorLanguage;
import imgui.extension.texteditor.flag.TextEditorScroll;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiHoveredFlags;
import imgui.flag.ImGuiKey;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImInt;
import imgui.type.ImString;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
final class ScriptEditor {
    private static final String TITLE = "Java Scripts";
    private static final String SOURCE_AREA = "Source";
    private static final String STARTER = """
            // Use game to control your network and logger to write to Output.
            // Compiling Behavior, PacketRoutingPredicate, and RoutingTargetSelector classes registers them automatically.
            logger.println("Script ready");
            """;
    private static final String[] TEMPLATE_NAMES = {
            "Starter", "Behavior", "PacketHandler", "RoutingPredicate", "TargetSelector"
    };
    private static final String[] TEMPLATE_SOURCES = {
            STARTER,
            """
            import com.mixfa.freq_wars.api.core.Behavior;
            import com.mixfa.freq_wars.api.model.NetworkPacket;
            import com.mixfa.freq_wars.api.network.PacketReceivedResult;
            import com.mixfa.freq_wars.api.network.StructureControl;

            public class CustomBehavior implements Behavior {
                private final StructureControl ctrl;

                public CustomBehavior(StructureControl ctrl) {
                    this.ctrl = ctrl;
                }

                @Override
                public PacketReceivedResult onPacketReceived(StructureControl self, NetworkPacket packet,
                                                             StructureControl source, long flags) {
                    return PacketReceivedResult.SKIPPED;
                }
            }
            """,
            """
            import com.mixfa.freq_wars.api.model.NetworkPacket;
            import com.mixfa.freq_wars.api.network.PacketHandler;
            import com.mixfa.freq_wars.api.network.PacketReceivedResult;
            import com.mixfa.freq_wars.api.network.StructureControl;

            public class CustomHandler implements PacketHandler {
                public CustomHandler(StructureControl ctrl) {}

                @Override
                public PacketReceivedResult onPacketReceived(StructureControl self, NetworkPacket packet,
                                                             StructureControl source, long flags) {
                    return PacketReceivedResult.SKIPPED;
                }
            }
            """,
            """
            import com.mixfa.freq_wars.api.enumeration.RoutingType;
            import com.mixfa.freq_wars.api.model.NetworkPacket;
            import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
            import com.mixfa.freq_wars.api.network.StructureControl;

            public class CustomPredicate implements PacketRoutingPredicate {
                public CustomPredicate(StructureControl ctrl) {}

                @Override
                public RoutingType shouldRoute(StructureControl self, NetworkPacket packet, StructureControl source) {
                    return RoutingType.ROUTE;
                }
            }
            """,
            """
            import com.mixfa.freq_wars.api.model.NetworkPacket;
            import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
            import com.mixfa.freq_wars.api.network.StructureControl;

            public class CustomTargetSelector implements RoutingTargetSelector {
                public CustomTargetSelector(StructureControl ctrl) {}

                @Override
                public boolean test(StructureControl source, StructureControl candidate, NetworkPacket packet) {
                    return candidate.isHealthy() && candidate.isEnabled();
                }
            }
            """
    };
    private static final int OUTPUT_LIMIT = 12_000;
    private static final long SAVE_DELAY = TimeUnit.MILLISECONDS.toNanos(650);
    private static final long SUGGEST_DELAY = TimeUnit.MILLISECONDS.toNanos(220);
    private static final int VISIBLE_SUGGESTIONS = 7;

    private final ScriptLibrary library = new ScriptLibrary(
            Path.of(System.getProperty("user.home"), ".freq-wars", "scripts"));
    private final SystemsContainer systems;
    private final CodeExecutionSystem engine;
    private final ScriptHover hover;
    private final ImString newName = new ImString(256);
    private final ImString renameField = new ImString(256);
    private final ImInt selectedTemplate = new ImInt(0);
    private final TextEditorCursorPosition cursor = new TextEditorCursorPosition();

    private TextEditor editor;
    private List<String> scripts = List.of();
    private String activeScript;
    private String source = "";
    private String savedSource = "";
    private long undoIndex;
    private long saveAt;
    private String storageError;
    private String output = "Compile a script to see its output here.";
    private boolean openRequested;
    private boolean opened;
    private boolean focusEditor;

    private record SuggestionResponse(long revision, CodeExecutionSystem.Completions items) {}
    private record CompletionMenu(float x, float y, float width, float height) {
        boolean containsMouse() {
            return ImGui.isMouseHoveringRect(x, y, x + width, y + height, false);
        }
    }

    private long revision;
    private long suggestAt;
    private CompletableFuture<SuggestionResponse> pending;
    private CodeExecutionSystem.Completions suggestions;
    private CompletionMenu completionMenu;
    private int selectedSuggestion;
    private boolean scrollToSuggestion;

    ScriptEditor(SystemsContainer systems) {
        this.systems = systems;
        this.engine = systems.codeExecutionSystem();
        hover = new ScriptHover(engine, TITLE + "/" + SOURCE_AREA + "_");
    }

    void open() {
        openRequested = true;
        opened = true;
    }

    boolean isOpen() {
        return opened;
    }

    void render() {
        if (!opened) return;
        if (openRequested) {
            openRequested = false;
            if (editor == null) {
                editor = new TextEditor();
                // The bundled C-family lexer supports Java's comments, strings, numbers and shared keywords.
                editor.setLanguage(TextEditorLanguage.Cs());
                editor.setDarkPalette();
                editor.setTabSize(4);
                editor.setInsertSpacesOnTabs(true);
                editor.setShowWhitespacesEnabled(false);
                editor.setShowLineNumbersEnabled(true);
                editor.setShowMatchingBrackets(true);
                editor.setAutoIndentEnabled(true);
            }
            refreshLibrary();
            if (activeScript == null && !scripts.isEmpty()) load(scripts.getFirst());
            ImGui.openPopup(TITLE);
        }

        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(970, Gdx.graphics.getWidth() - 24),
                Math.min(690, Gdx.graphics.getHeight() - 24), ImGuiCond.Always);
        if (!ImGui.beginPopupModal(TITLE, ImGuiWindowFlags.NoResize | ImGuiWindowFlags.NoCollapse
                | ImGuiWindowFlags.NoSavedSettings)) return;
        try {
            boolean close = EscapeKeyInput.consumePress();
            if (completionMenu != null && (close || ImGui.isMouseClicked(0) && !completionMenu.containsMouse())) {
                invalidateSuggestions();
                close = false;
            }
            close |= toolbar();
            if (close && save()) {
                invalidateSuggestions();
                hover.clear();
                opened = false;
                ImGui.closeCurrentPopup();
                return;
            }

            if (storageError != null) ImGui.textColored(255, 145, 120, 255, storageError);
            if (activeScript == null) {
                ImGui.textDisabled("Create a script to start writing Java.");
                return;
            }

            String portStatus = engine.serverPort() > 0 ? "   Bridge :" + engine.serverPort() : "   Bridge offline";
            ImGui.textDisabled("Ctrl+S Save   Ctrl+Enter / F5 Compile   Ctrl+Space Complete   Tab/Enter Insert" + portStatus);
            float footerHeight = Math.min(140, ImGui.getContentRegionAvailY() * .25f);
            float editorHeight = Math.max(60, ImGui.getContentRegionAvailY() - footerHeight - 8);
            boolean handled = handleCompletionKeys();
            // Give the completion menu the key for this frame so the native editor does not also act on it.
            if (handled) ImGui.setWindowFocus();
            editor.render(SOURCE_AREA, -1, editorHeight, true);
            int editorId = ImGui.getItemID();
            float left = ImGui.getItemRectMinX();
            float top = ImGui.getItemRectMinY();
            float right = ImGui.getItemRectMaxX();
            float bottom = ImGui.getItemRectMaxY();
            if (handled || focusEditor) {
                editor.setFocus();
                focusEditor = false;
            }

            boolean edited = readEditorChanges();
            if (saveAt != 0 && System.nanoTime() - saveAt >= 0) save();
            updateSuggestions(edited, ImGui.getIO().getKeyCtrl() && ImGui.isKeyPressed(ImGuiKey.Space, false)
                    && !ImGui.isAnyItemActive());
            outputPanel();
            drawCompletionMenu(left, top, right, bottom);
            boolean overCode = ImGui.isWindowHovered(ImGuiHoveredFlags.ChildWindows) && !ImGui.isAnyMouseDown()
                    && ImGui.isMouseHoveringRect(left, top, right, bottom, false)
                    && (completionMenu == null || !completionMenu.containsMouse());
            hover.render(editor, editorId, source, right, bottom, overCode);
        } finally {
            ImGui.endPopup();
        }
    }

    private boolean toolbar() {
        ImGui.setNextItemWidth(Math.min(245, ImGui.getContentRegionAvailX() * .35f));
        if (ImGui.beginCombo("##openScript", activeScript == null ? "Open script" : activeScript)) {
            refreshLibrary();
            if (scripts.isEmpty()) ImGui.textDisabled("No saved scripts");
            for (String script : scripts) {
                if (ImGui.selectable(script, script.equals(activeScript)) && !script.equals(activeScript) && save())
                    load(script);
            }
            ImGui.endCombo();
        }
        ImGui.sameLine();
        ImGui.beginDisabled(activeScript == null);
        if (ImGui.button("Save") || activeScript != null && ImGui.getIO().getKeyCtrl()
                && ImGui.isKeyPressed(ImGuiKey.S, false)) save();
        ImGui.sameLine();
        ImGui.pushStyleColor(ImGuiCol.Button, 36, 100, 133, 255);
        ImGui.pushStyleColor(ImGuiCol.ButtonHovered, 44, 128, 163, 255);
        boolean compileShortcut = activeScript != null && completionMenu == null
                && ((ImGui.getIO().getKeyCtrl() && (ImGui.isKeyPressed(ImGuiKey.Enter, false)
                        || ImGui.isKeyPressed(ImGuiKey.KeypadEnter, false)))
                    || ImGui.isKeyPressed(ImGuiKey.F5, false));
        boolean compile = ImGui.button("Compile") || compileShortcut;
        ImGui.popStyleColor(2);
        if (ImGui.isItemHovered()) ImGui.setTooltip("Run this script in the current game (Ctrl+Enter or F5).");
        ImGui.sameLine();
        if (ImGui.button("Rename")) {
            renameField.set(activeScript == null ? "" : activeScript.replaceFirst("(?i)\\.java$", ""));
            ImGui.openPopup("Rename script");
        }
        ImGui.sameLine();
        if (ImGui.button("Delete")) ImGui.openPopup("Delete script");
        ImGui.endDisabled();
        if (compile) compile();
        ImGui.sameLine();
        boolean close = ImGui.button("Close");
        if (activeScript != null) {
            ImGui.sameLine();
            ImGui.textDisabled(source.equals(savedSource) ? "Saved" : "Unsaved");
        }

        if (ImGui.beginPopupModal("Rename script", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.inputTextWithHint("##renameScript", "New script name", renameField);
            boolean confirm = ImGui.button("Rename")
                    || ImGui.isKeyPressed(ImGuiKey.Enter, false) || ImGui.isKeyPressed(ImGuiKey.KeypadEnter, false);
            ImGui.sameLine();
            if (ImGui.button("Cancel") || EscapeKeyInput.consumePress()) ImGui.closeCurrentPopup();
            if (confirm) {
                renameActive();
                ImGui.closeCurrentPopup();
            }
            ImGui.endPopup();
        }
        if (ImGui.beginPopupModal("Delete script", ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.textWrapped("Delete " + activeScript + "? This removes the file from disk.");
            if (ImGui.button("Delete")) {
                deleteActive();
                ImGui.closeCurrentPopup();
            }
            ImGui.sameLine();
            if (ImGui.button("Cancel") || EscapeKeyInput.consumePress()) ImGui.closeCurrentPopup();
            ImGui.endPopup();
        }

        ImGui.setNextItemWidth(Math.min(200, ImGui.getContentRegionAvailX() * .42f));
        ImGui.inputTextWithHint("##newScript", "Script name (optional)", newName);
        boolean create = ImGui.isItemDeactivated()
                && (ImGui.isKeyPressed(ImGuiKey.Enter, false) || ImGui.isKeyPressed(ImGuiKey.KeypadEnter, false));
        ImGui.sameLine();
        ImGui.setNextItemWidth(145);
        ImGui.combo("##template", selectedTemplate, TEMPLATE_NAMES);
        ImGui.sameLine();
        if (ImGui.button("New") || create) create();
        return close;
    }

    private void refreshLibrary() {
        try {
            scripts = library.list();
        } catch (IOException e) {
            storageError = "Could not list scripts: " + e.getMessage();
        }
    }

    private void create() {
        if (!save()) return;
        try {
            String template = TEMPLATE_SOURCES[Math.clamp(selectedTemplate.get(), 0, TEMPLATE_SOURCES.length - 1)];
            var name = library.create(newName.get(), template);
            newName.clear();
            openSource(name, template);
            refreshLibrary();
        } catch (FileAlreadyExistsException e) {
            storageError = "A script with that name already exists.";
        } catch (IllegalArgumentException e) {
            storageError = e.getMessage();
        } catch (IOException e) {
            storageError = "Could not create script. " + e.getMessage();
        }
    }

    private void renameActive() {
        if (activeScript == null || !save()) return;
        try {
            activeScript = library.rename(activeScript, renameField.get());
            storageError = null;
            refreshLibrary();
        } catch (FileAlreadyExistsException e) {
            storageError = "A script with that name already exists.";
        } catch (IllegalArgumentException e) {
            storageError = e.getMessage();
        } catch (IOException e) {
            storageError = "Could not rename script: " + e.getMessage();
        }
    }

    private void deleteActive() {
        if (activeScript == null) return;
        try {
            library.delete(activeScript);
            activeScript = null;
            source = "";
            savedSource = "";
            storageError = null;
            refreshLibrary();
            if (!scripts.isEmpty()) load(scripts.getFirst());
            else {
                editor.setText("");
                output = "Create a script to start writing Java.";
            }
        } catch (IOException e) {
            storageError = "Could not delete script: " + e.getMessage();
        }
    }

    private void load(String name) {
        try {
            openSource(name, library.read(name));
        } catch (IOException e) {
            storageError = "Could not open script: " + e.getMessage();
        }
    }

    private void openSource(String name, String text) {
        activeScript = name;
        editor.setText(text);
        editor.setCursor(0, 0);
        editor.scrollToLine(0, TextEditorScroll.alignTop);
        focusEditor = true;
        source = editor.getText();
        savedSource = source;
        undoIndex = editor.getUndoIndex();
        storageError = null;
        output = "Compile this script to see its output here.";
        invalidateSuggestions();
        hover.clear();
    }

    private boolean save() {
        saveAt = 0;
        if (activeScript == null || source.equals(savedSource)) return true;
        try {
            library.save(activeScript, source);
            savedSource = source;
            storageError = null;
            return true;
        } catch (IOException e) {
            storageError = "Could not save script: " + e.getMessage();
            return false;
        }
    }

    private boolean readEditorChanges() {
        long index = editor.getUndoIndex();
        if (index == undoIndex) return false;
        undoIndex = index;
        source = editor.getText();
        saveAt = System.nanoTime() + SAVE_DELAY;
        return true;
    }

    private void compile() {
        if (source.isBlank()) {
            output = "Write some Java before compiling.";
            return;
        }
        var transcript = new StringBuffer();
        long startedAt = System.nanoTime();
        try {
            engine.runCode(source, line -> {
                synchronized (transcript) {
                    int available = OUTPUT_LIMIT - transcript.length();
                    if (available > 0)
                        transcript.append(line, 0, Math.min(available, line.length())).append('\n');
                }
            });
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
            output = transcript.isEmpty() ? "Execution finished in " + elapsedMs + " ms." : transcript.toString();
            if (transcript.length() >= OUTPUT_LIMIT) output += "\nOutput truncated.";
            var registrationMessages = autoRegister(engine.drainLoadedClasses());
            if (!registrationMessages.isEmpty())
                output += (output.endsWith("\n") ? "" : "\n") + String.join("\n", registrationMessages);
        } catch (RuntimeException e) {
            output = transcript + "\nExecution failed: " + e.getMessage();
            log.error("Script execution failed", e);
        }
        invalidateSuggestions();
        hover.clear();
    }

    private List<String> autoRegister(List<Class<?>> classes) {
        var messages = new ArrayList<String>();
        for (Class<?> type : classes) {
            if (type.isInterface() || Modifier.isAbstract(type.getModifiers()) || type.getSimpleName().isBlank())
                continue;

            var registrations = new ArrayList<String>();
            try {
                if (Behavior.class.isAssignableFrom(type)) {
                    var behaviorClass = type.asSubclass(Behavior.class);
                    systems.game().registerCreator(type.getSimpleName(), behaviorClass);
                    systems.game().registerPacketHandler(type.getSimpleName(), behaviorClass);
                    registrations.add("structure creator");
                    registrations.add("packet handler");
                } else if (PacketHandler.class.isAssignableFrom(type)) {
                    systems.game().registerPacketHandler(type.getSimpleName(), type.asSubclass(PacketHandler.class));
                    registrations.add("packet handler");
                }
                if (PacketRoutingPredicate.class.isAssignableFrom(type)) {
                    systems.game().registerPacketRoutingPredicate(type.getSimpleName(),
                            type.asSubclass(PacketRoutingPredicate.class));
                    registrations.add("packet routing predicate");
                }
                if (RoutingTargetSelector.class.isAssignableFrom(type)) {
                    systems.game().registerRoutingTargetSelector(type.getSimpleName(),
                            type.asSubclass(RoutingTargetSelector.class));
                    registrations.add("routing target selector");
                }
                if (RoutingObserver.class.isAssignableFrom(type)) {
                    systems.game().registerRoutingObserver(type.getSimpleName(),
                            type.asSubclass(RoutingObserver.class));
                    registrations.add("routing observer");
                }
                if (!registrations.isEmpty())
                    messages.add("Auto-registered " + type.getSimpleName() + " as " + String.join(", ", registrations) + ".");
            } catch (RuntimeException e) {
                log.warn("Could not auto-register editor class {}", type.getName(), e);
                messages.add("Could not auto-register " + type.getSimpleName() + ": " + e.getMessage());
            }
        }
        return messages;
    }

    private void invalidateSuggestions() {
        revision++;
        suggestAt = 0;
        suggestions = null;
        completionMenu = null;
        selectedSuggestion = 0;
        scrollToSuggestion = false;
    }

    private void updateSuggestions(boolean edited, boolean requested) {
        var position = editor.getMainCursorPosition();
        boolean moved = !position.equals(cursor);
        cursor.set(position.line, position.column);
        if (edited || moved || requested) invalidateSuggestions();

        if (requested) suggestAt = System.nanoTime();
        else if (edited && !editor.anyCursorHasSelection()) {
            int offset = cursorOffset();
            if (offset > 0 && (source.charAt(offset - 1) == '.'
                    || Character.isJavaIdentifierPart(source.codePointBefore(offset))))
                suggestAt = System.nanoTime() + SUGGEST_DELAY;
        }

        if (pending != null && pending.isDone()) {
            var response = pending.join();
            pending = null;
            if (response.revision == revision) suggestions = response.items;
        }
        if (pending == null && suggestAt != 0 && System.nanoTime() - suggestAt >= 0) {
            suggestAt = 0;
            String draft = source;
            long requestRevision = revision;
            int offset = cursorOffset();
            pending = CompletableFuture.supplyAsync(() -> new SuggestionResponse(requestRevision, engine.complete(draft, offset)))
                    .exceptionally(e -> {
                        log.warn("Could not get Java suggestions", e);
                        return new SuggestionResponse(requestRevision, null);
                    });
        }
    }

    private boolean handleCompletionKeys() {
        if (completionMenu == null || ImGui.isAnyItemActive() || ImGui.getIO().getKeyCtrl()
                || ImGui.getIO().getKeyAlt() || ImGui.getIO().getKeyShift() || ImGui.getIO().getKeySuper()) return false;
        if (ImGui.isKeyPressed(ImGuiKey.Tab, false) || ImGui.isKeyPressed(ImGuiKey.Enter, false)
                || ImGui.isKeyPressed(ImGuiKey.KeypadEnter, false)) {
            insert(suggestions.suggestions().get(selectedSuggestion));
            return true;
        }
        int step = (ImGui.isKeyPressed(ImGuiKey.DownArrow) ? 1 : 0) - (ImGui.isKeyPressed(ImGuiKey.UpArrow) ? 1 : 0);
        if (step == 0) return false;
        selectedSuggestion = Math.clamp(selectedSuggestion + step, 0, suggestions.suggestions().size() - 1);
        scrollToSuggestion = true;
        return true;
    }

    private void outputPanel() {
        if (ImGui.beginChild("Script output", 0, 0, ImGuiChildFlags.Borders)) {
            ImGui.separatorText("Output");
            ImGui.pushTextWrapPos();
            ImGui.textUnformatted(output);
            ImGui.popTextWrapPos();
        }
        ImGui.endChild();
    }

    private void drawCompletionMenu(float left, float top, float right, float bottom) {
        boolean opening = completionMenu == null;
        completionMenu = null;
        if (suggestions == null || suggestions.suggestions().isEmpty()
                || cursor.line < editor.getFirstVisibleLine() || cursor.line > editor.getLastVisibleLine()
                || cursor.column < editor.getFirstVisibleColumn() || cursor.column > editor.getLastVisibleColumn()) return;

        List<String> items = suggestions.suggestions();
        float glyph = editor.getGlyphWidth();
        float line = editor.getLineHeight();
        int gutterDigits = Integer.toString(editor.getLineCount()).length();
        var padding = ImGui.getStyle().getWindowPadding();
        // Use the code font and the visible text origin of the native editor child.
        float caretX = left + padding.x + glyph * (gutterDigits + 4 + cursor.column - editor.getFirstVisibleColumn());
        float caretY = top + padding.y + line * (cursor.line - editor.getFirstVisibleLine());
        float rowHeight = ImGui.getTextLineHeightWithSpacing();
        float height = Math.min(rowHeight * Math.min(VISIBLE_SUGGESTIONS, items.size()) + padding.y * 2,
                Math.max(bottom - caretY - line, caretY - top));
        if (height < rowHeight + padding.y * 2) return;
        float labelWidth = (float) items.stream().mapToDouble(ImGui::calcTextSizeX).max().orElse(0);
        float width = Math.min(Math.max(150, labelWidth + padding.x * 2 + ImGui.getStyle().getScrollbarSize()), right - left);
        float x = Math.clamp(caretX, left, right - width);
        float y = caretY + line + height <= bottom ? caretY + line : caretY - height;
        completionMenu = new CompletionMenu(x, y, width, height);

        ImGui.setCursorScreenPos(x, y);
        if (opening) ImGui.setNextWindowScroll(0, 0);
        ImGui.pushStyleColor(ImGuiCol.ChildBg, 15, 27, 45, 255);
        String picked = null;
        if (ImGui.beginChild("##completions", width, height, ImGuiChildFlags.Borders,
                ImGuiWindowFlags.NoFocusOnAppearing | ImGuiWindowFlags.NoNav)) {
            for (int i = 0; i < items.size(); i++) {
                String item = items.get(i);
                if (ImGui.selectable(item, i == selectedSuggestion)) picked = item;
                if (scrollToSuggestion && i == selectedSuggestion) ImGui.setScrollHereY();
            }
        }
        ImGui.endChild();
        ImGui.popStyleColor();
        scrollToSuggestion = false;
        if (picked != null) {
            insert(picked);
            editor.setFocus();
        }
    }

    private void insert(String completion) {
        int offset = cursorOffset();
        int lineStart = source.lastIndexOf('\n', offset - 1) + 1;
        int anchor = suggestions.anchor();
        if (anchor < lineStart || anchor > offset) return;

        int end = offset;
        while (end < source.length() && Character.isJavaIdentifierPart(source.codePointAt(end)))
            end += Character.charCount(source.codePointAt(end));
        int paren = completion.indexOf('(');
        boolean existingParen = paren >= 0 && end < source.length() && source.charAt(end) == '(';
        boolean addClosingParen = completion.endsWith("(") && !existingParen;
        if (existingParen) completion = completion.substring(0, paren);
        int startColumn = column(lineStart, anchor);
        String replacement = addClosingParen ? completion + ")" : completion;
        editor.clearCursors();
        editor.replaceSectionText(cursor.line, startColumn, cursor.line, column(lineStart, end), replacement);
        if (addClosingParen)
            editor.setCursor(cursor.line, startColumn + completion.codePointCount(0, completion.length()));
        readEditorChanges();
        invalidateSuggestions();
    }

    private int cursorOffset() {
        return editor.getSectionText(0, 0, cursor.line, cursor.column).length();
    }

    private int column(int start, int end) {
        int column = 0;
        for (int index = start; index < end;) {
            int ch = source.codePointAt(index);
            column += ch == '\t' ? editor.getTabSize() - column % editor.getTabSize() : 1;
            index += Character.charCount(ch);
        }
        return column;
    }

    void dispose() {
        if (!save()) log.error(storageError);
        if (pending != null) pending.cancel(false);
        hover.dispose();
        if (editor != null) editor.destroy();
    }
}
