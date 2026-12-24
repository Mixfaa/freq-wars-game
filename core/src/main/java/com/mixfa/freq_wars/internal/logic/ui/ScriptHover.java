package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem.ElementDocumentation;
import imgui.ImGui;
import imgui.extension.texteditor.TextEditor;
import imgui.flag.ImGuiCol;
import lombok.extern.slf4j.Slf4j;

import javax.lang.model.SourceVersion;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
final class ScriptHover {
    private static final double HOVER_DELAY = .45;
    private static final int MAX_SIGNATURES = 5;
    private static final int MAX_DOC_LENGTH = 850;
    private static final HexFormat WINDOW_ID = HexFormat.of().withUpperCase();
    private static final Pattern INLINE_TAG = Pattern.compile(
            "\\{@(?:code|literal)\\s+([^{}]+)}|\\{@link(?:plain)?\\s+(\\S+?)(?:\\s+([^{}]+))?}");

    private record Target(String source, int line, int wordEnd) {}
    private record Result(Target target, List<ElementDocumentation> docs) {}

    private final CodeExecutionSystem engine;
    private final String childWindowPrefix;
    private Target target;
    private double hoveredAt;
    private boolean requested;
    private CompletableFuture<Result> pending;
    private List<ElementDocumentation> docs = List.of();

    ScriptHover(CodeExecutionSystem engine, String childWindowPrefix) {
        this.engine = engine;
        this.childWindowPrefix = childWindowPrefix;
    }

    void render(TextEditor editor, int childId, String source, float right, float bottom, boolean overCode) {
        Target next = overCode ? wordAtMouse(editor, childId, source, right, bottom) : null;
        if (!Objects.equals(next, target)) {
            clear();
            target = next;
            hoveredAt = ImGui.getTime();
        }

        if (pending != null && pending.isDone()) {
            Result result = pending.join();
            pending = null;
            if (result.target == target) docs = result.docs;
        }
        if (target == null) return;
        if (!requested && pending == null && ImGui.getTime() - hoveredAt >= HOVER_DELAY) {
            Target query = target;
            int wordEnd = editor.getSectionText(0, 0, query.line, 0).length() + query.wordEnd;
            int position = documentationPosition(query.source, wordEnd);
            requested = true;
            pending = CompletableFuture.supplyAsync(() -> {
                var documentation = engine.documentation(query.source, position).stream()
                        .map(element -> new ElementDocumentation(element.signature(),
                                element.doc() == null ? null : displayText(element.doc())))
                        .toList();
                return new Result(query, documentation);
            })
                    .exceptionally(error -> {
                        log.debug("Could not get Java hover documentation", error);
                        return new Result(query, List.of());
                    });
        }
        if (!docs.isEmpty()) tooltip();
    }

    private Target wordAtMouse(TextEditor editor, int childId, String source, float right, float bottom) {
        // BeginChild names the native editor window using the parent path and the child item ID.
        var window = imgui.internal.ImGui.findWindowByName(childWindowPrefix + WINDOW_ID.toHexDigits(childId));
        if (window.isNotValidPtr()) return null;
        float scrollbar = ImGui.getStyle().getScrollbarSize();
        if (ImGui.getMousePosX() >= right - (window.getScrollbarY() ? scrollbar : 0)
                || ImGui.getMousePosY() >= bottom - (window.getScrollbarX() ? scrollbar : 0)) return null;

        // The native window origin includes smooth scrolling and its window padding.
        var origin = imgui.internal.ImGui.windowRectRelToAbs(window, 0, 0, 0, 0).min;
        float glyphWidth = editor.getGlyphWidth();
        float lineHeight = editor.getLineHeight();
        if (glyphWidth <= 0 || lineHeight <= 0) return null;
        int line = (int) Math.floor((ImGui.getMousePosY() - origin.y) / lineHeight);
        int gutter = Integer.toString(editor.getLineCount()).length() + 4;
        int column = (int) Math.floor((ImGui.getMousePosX() - origin.x) / glyphWidth) - gutter;
        if (line < 0 || line >= editor.getLineCount() || column < 0) return null;
        int wordEnd = identifierEnd(editor.getLineText(line), column, editor.getTabSize());
        return wordEnd == -1 ? null : new Target(source, line, wordEnd);
    }

    static int identifierEnd(String line, int column, int tabSize) {
        int offset = 0;
        for (int cell = 0; offset < line.length();) {
            int ch = line.codePointAt(offset);
            cell += ch == '\t' ? tabSize - cell % tabSize : 1;
            if (column < cell) break;
            offset += Character.charCount(ch);
        }
        if (offset == line.length() || !Character.isJavaIdentifierPart(line.codePointAt(offset))) return -1;

        int start = offset;
        while (start > 0 && Character.isJavaIdentifierPart(line.codePointBefore(start)))
            start -= Character.charCount(line.codePointBefore(start));
        if (!Character.isJavaIdentifierStart(line.codePointAt(start))) return -1;

        int end = offset;
        while (end < line.length() && Character.isJavaIdentifierPart(line.codePointAt(end)))
            end += Character.charCount(line.codePointAt(end));
        return SourceVersion.isKeyword(line.substring(start, end)) ? -1 : end;
    }

    static int documentationPosition(String source, int wordEnd) {
        int next = wordEnd;
        while (next < source.length() && Character.isWhitespace(source.charAt(next))) next++;
        // JShell analyzes the prefix before the query position. Including '(' resolves method overloads.
        return next < source.length() && source.charAt(next) == '(' ? next + 1 : wordEnd;
    }

    private void tooltip() {
        ImGui.beginTooltip();
        ImGui.pushTextWrapPos(ImGui.getCursorPosX() + Math.min(550, ImGui.getIO().getDisplaySizeX() * .65f));
        boolean showedDoc = false;
        int visible = Math.min(MAX_SIGNATURES, docs.size());
        for (int i = 0; i < visible; i++) {
            var element = docs.get(i);
            ImGui.pushStyleColor(ImGuiCol.Text, 120, 222, 246, 255);
            ImGui.textUnformatted(element.signature());
            ImGui.popStyleColor();
            if (!showedDoc && element.doc() != null && !element.doc().isBlank()) {
                ImGui.textUnformatted(element.doc());
                showedDoc = true;
            }
        }
        if (visible < docs.size()) ImGui.textDisabled((docs.size() - visible) + " more overloads");
        ImGui.popTextWrapPos();
        ImGui.endTooltip();
    }

    static String displayText(String doc) {
        String plain = doc.replaceAll("(?i)<(?:br|/?p|/?pre|/li)\\b[^>]*>", "\n")
                .replaceAll("(?i)<li\\b[^>]*>", " • ")
                .replaceAll("(?i)</?(?:code|em|i|b|strong|a|ul|ol|dl|dt|dd|div|span|blockquote)\\b[^>]*>", "");
        plain = INLINE_TAG.matcher(plain).replaceAll(tag -> Matcher.quoteReplacement(
                tag.group(1) != null ? tag.group(1) : tag.group(3) != null ? tag.group(3) : tag.group(2)));
        plain = plain.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                .replace("&quot;", "\"").replace("&nbsp;", " ").replace("&#39;", "'")
                .replaceAll("(?m)^[ \\t]+", "").replaceAll("\\n{3,}", "\n\n").strip();
        if (plain.length() <= MAX_DOC_LENGTH) return plain;
        int end = plain.lastIndexOf(' ', MAX_DOC_LENGTH);
        return plain.substring(0, end < MAX_DOC_LENGTH / 2 ? MAX_DOC_LENGTH : end).stripTrailing() + "…";
    }

    void clear() {
        target = null;
        requested = false;
        docs = List.of();
    }

    void dispose() {
        if (pending != null) pending.cancel(false);
    }
}
