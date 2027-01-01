package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.mixfa.freq_wars.internal.logic.events.NotificationSink;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public class NotificationDisplay implements NotificationSink {
    private record BurnedKey(int entityKey, ResourceType resource) {
    }

    record Entry(String title, String message, NotificationType type, List<RecoverableAction> actions) {
    }

    private List<GameEvents.Subscription> eventSubscriptions = List.of();
    private BiConsumer<Integer, Integer> focusHandler;
    private final Map<BurnedKey, Long> burnedTotals = new HashMap<>();
    private final Map<BurnedKey, Key> burnedKeys = new HashMap<>();

    public void setFocusHandler(BiConsumer<Integer, Integer> focusHandler) {
        this.focusHandler = focusHandler;
    }

    public void bind(GameEvents events) {
        unbind();
        eventSubscriptions = List.of(
            events.subscribe(GameEvent.Burned.class, e -> recordBurned(e.resource(), e.amount(), e.entity())),
            events.subscribe(GameEvent.Researched.class, e -> add("Research complete",
                e.topic().title + " / " + e.topic().unlocks, NotificationType.GOOD)),
            events.subscribe(GameEvent.ProjectAdvanced.class, e -> {
                if (e.phase() == Phase.COMPLETE)
                    add("Victory", "Ascension complete. Your network is free. Keep building!", NotificationType.GOOD);
                else add("Project Ascension", e.phase().title, NotificationType.GOOD);
            }),
            events.subscribe(GameEvent.UploadInterrupted.class, e -> add("Upload interrupted",
                e.reason() + ". Relaunch from Project Ascension.", NotificationType.BAD)),
            events.subscribe(GameEvent.EmissionWaveTriggered.class, e -> {
                List<RecoverableAction> actions = e.hasSpawner()
                    ? withTileLocate(List.of(), e.spawnerX(), e.spawnerY())
                    : List.of();
                add(
                    "Wave " + e.waveNumber() + " incoming",
                    "Network emission hit " + Math.round(e.emission()) + ". Next wave at " + Math.round(e.nextLimit()) + ".",
                    NotificationType.BAD,
                    actions,
                    WAVE_ALERT_TIME
                );
            }),
            events.subscribe(GameEvent.PlayerRespawned.class, _ -> add("Respawned",
                "Returned to core with full health.", NotificationType.INFO)),
            events.subscribe(GameEvent.ExceptionOccurred.class, e -> {
                String message = e.ex().getMessage() == null || e.ex().getMessage().isBlank()
                    ? e.ex().getClass().getSimpleName() : e.ex().getMessage();
                if (e.entity().isPresent()) {
                    var entity = e.entity().get();
                    var logCmp = LogComponent.mapper.get(entity);
                    if (logCmp != null) logCmp.add(e);
                    addForEntity(entity, "Exception occurred!", message, NotificationType.BAD, List.of());
                } else {
                    add("Exception occurred!", message, NotificationType.BAD, List.of());
                }
            })
        );
    }

    private void recordBurned(ResourceType resource, long amount, Optional<Entity> entityOpt) {
        var entity = entityOpt.orElse(null);
        int entityKey = -1;
        if (entity != null) {
            int id = Flags.extractId(entity.flags);
            entityKey = id != 0 ? id : System.identityHashCode(entity);
        }
        var groupKey = new BurnedKey(entityKey, resource);
        var previousKey = burnedKeys.get(groupKey);
        long total = amount;
        if (previousKey != null && notifications.containsKey(previousKey)) {
            total += burnedTotals.getOrDefault(groupKey, 0L);
            notifications.remove(previousKey);
        }
        burnedTotals.put(groupKey, total);
        String body = formatEntityMessage(entity, ProductionTreeTable.label(resource) + "   " + total);
        var actions = withEntityLocate(List.of(), entity);
        var key = new Key("Resource burned", body, NotificationType.BAD);
        burnedKeys.put(groupKey, key);
        notifications.put(key, new Notice(actions, elapsed + DEFAULT_TIME));
    }

    public void unbind() {
        eventSubscriptions.forEach(GameEvents.Subscription::close);
        eventSubscriptions = List.of();
    }

    public static final float DEFAULT_TIME = 3.5f;
    public static final float WAVE_ALERT_TIME = 8.0f;

    // Repeated warnings may supply a fresh callback every tick.
    private record Key(String title, String message, NotificationType type) {
    }

    private record Notice(List<RecoverableAction> actions, float expires) {
    }

    private final Map<Key, Notice> notifications = new LinkedHashMap<>();
    private float elapsed;

    public void add(String title, String message, NotificationType type) {
        add(title, message, type, List.of());
    }

    public void add(String title, String message, NotificationType type, List<RecoverableAction> actions) {
        add(title, message, type, actions, DEFAULT_TIME);
    }

    public void add(String title, String message, NotificationType type, List<RecoverableAction> actions, float durationSeconds) {
        notifications.put(new Key(title, message, type), new Notice(List.copyOf(actions), elapsed + durationSeconds));
    }

    public void addForEntity(Entity entity, String title, String message, NotificationType type) {
        addForEntity(entity, title, message, type, List.of());
    }

    public void addForEntity(Entity entity, String title, String message, NotificationType type, List<RecoverableAction> actions) {
        String body = formatEntityMessage(entity, message);
        add(title, body, type, withEntityLocate(actions, entity));
    }

    @Override
    public void addForStructure(StructureControl structure, String title, String message,
                                NotificationType type, List<RecoverableAction> actions) {
        if (structure instanceof StructureControlImpl impl) {
            addForEntity(impl.entity, title, message, type, actions);
            return;
        }
        if (structure == null) {
            add(title, message, type, actions);
            return;
        }
        String label = StructureIcons.textName(structure);
        String body = formatStructureMessage(label, structure.name(), message);
        add(title, body, type, withTileLocate(actions, structure.x(), structure.y()));
    }

    public void addForTile(String label, int tx, int ty, String title, String message, NotificationType type) {
        String body = formatStructureMessage(label, label, message);
        add(title, body, type, withTileLocate(List.of(), tx, ty));
    }

    private String formatEntityMessage(Entity entity, String message) {
        if (entity == null) return message;
        var nameCmp = NameComponent.mapper.get(entity);
        String rawName = nameCmp == null ? null : nameCmp.name;
        return formatStructureMessage(StructureIcons.textName(entity), rawName, message);
    }

    private static String formatStructureMessage(String structureName, String rawName, String message) {
        String text = message == null ? "" : message;
        if (structureName == null || structureName.isBlank()) return text;
        if (text.contains(structureName) || (rawName != null && !rawName.isBlank() && text.contains(rawName)))
            return text;
        return text.isBlank() ? structureName : structureName + "\n" + text;
    }

    private List<RecoverableAction> withEntityLocate(List<RecoverableAction> actions, Entity entity) {
        if (entity == null) return List.copyOf(actions);
        var pos = PositionComponent.mapper.get(entity);
        if (pos == null) return List.copyOf(actions);
        return withTileLocate(actions, pos.tilePosX(), pos.tilePosY());
    }

    private List<RecoverableAction> withTileLocate(List<RecoverableAction> actions, int tx, int ty) {
        if (focusHandler == null) return List.copyOf(actions);
        var combined = new ArrayList<RecoverableAction>(actions.size() + 1);
        combined.addAll(actions);
        combined.add(new RecoverableAction("Locate (" + tx + ", " + ty + ")", () -> {
            var handler = focusHandler;
            if (handler != null) handler.accept(tx, ty);
        }));
        return List.copyOf(combined);
    }

    List<Entry> entries() {
        var result = new ArrayList<Entry>(notifications.size());
        for (var entry : notifications.entrySet()) {
            var key = entry.getKey();
            result.add(new Entry(key.title, key.message, key.type, entry.getValue().actions));
        }
        return result;
    }

    static RecoverableAction buttons(List<RecoverableAction> actions) {
        RecoverableAction selected = null;
        int index = 0;
        for (var action : actions) {
            ImGui.pushID(index++);
            if (ImGui.button(action.caption())) selected = action;
            ImGui.popID();
        }
        return selected;
    }

    public void clearActions() {
        notifications.values().removeIf(notice -> !notice.actions.isEmpty());
    }

    public void update(float deltaTime) {
        elapsed += deltaTime;
        notifications.values().removeIf(notice -> notice.expires <= elapsed);
        burnedKeys.entrySet().removeIf(entry -> {
            if (!notifications.containsKey(entry.getValue())) {
                burnedTotals.remove(entry.getKey());
                return true;
            }
            return false;
        });
        if (notifications.isEmpty()) return;

        RecoverableAction selected = null;
        float bottom = Gdx.graphics.getHeight() - 15;
        var iterator = notifications.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var notification = entry.getKey();
            var actions = entry.getValue().actions;
            ImGui.setNextWindowPos(Gdx.graphics.getWidth() - 15, bottom, ImGuiCond.Always, 1, 1);
            ImGui.setNextWindowSize(300, 0);
            int flags = ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration
                | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoFocusOnAppearing;
            if (actions.isEmpty()) flags |= ImGuiWindowFlags.NoInputs;
            ImGui.begin("##notification" + notification.hashCode(), flags);
            ImGui.separatorText(notification.title);
            ImGui.pushStyleColor(
                ImGuiCol.Text,
                UiUtils.notificationTypeToColor(notification.type)
            );
            ImGui.textWrapped(notification.message);
            ImGui.popStyleColor();
            var clicked = buttons(actions);
            bottom -= ImGui.getWindowHeight() + 5;
            ImGui.end();
            if (clicked != null) {
                selected = clicked;
                iterator.remove();
            }
        }
        // Actions may enqueue another notification.
        if (selected != null) selected.runSafe();
    }
}
