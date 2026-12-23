package com.mixfa.freq_wars.internal.logic.industry;

import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;

@RequiredArgsConstructor
public final class ResearchSystem extends LogicEntitySystem implements InitializableSystem {
    private final CloudStorageSystem storage;
    private final StructureSystem inventory;
    private final EnumMap<Technology, Integer> progress = new EnumMap<>(Technology.class);
    private Technology active;
    private int ticks;

    public Technology active() { return active; }
    public int seconds(Technology tech) { return progress.getOrDefault(tech, 0); }
    public boolean unlocked(Technology tech) { return tech == null || seconds(tech) == tech.seconds; }
    public boolean available(Technology tech) { return tech.prerequisites.stream().allMatch(this::unlocked); }

    public void require(Technology tech) {
        if (!unlocked(tech)) throw new GameException("Research " + tech.title + " first");
    }

    /** Pre-research saves retain access to the modules and project stages they already built. */
    public void grandfather(Technology tech) {
        if (unlocked(tech)) return;
        for (var prerequisite : tech.prerequisites) grandfather(prerequisite);
        progress.put(tech, tech.seconds);
    }

    public void select(Technology tech) {
        if (active == tech) return;
        if (tech != null && (!available(tech) || unlocked(tech))) throw new GameException("Research unavailable");
        active = tech;
        ticks = 0;
    }

    @Override
    public void processLogic(float deltaTime) {
        if (active == null || ++ticks < GameConstants.TICKS_PER_SECOND) return;
        ticks = 0;
        if (!inventory.tryTakeMulti(active.costPerSecond, storage.getCloudStorageEntity())) return;
        progress.merge(active, 1, Integer::sum);
        if (unlocked(active)) {
            var completed = active;
            active = null;
            inventory.events.publish(new GameEvent.Researched(completed));
        }
    }

    @Override
    public void initialize(int seed) {
        active = null;
        ticks = 0;
        progress.clear();
    }

    public record State(Technology active, int ticks, EnumMap<Technology, Integer> progress) {}

    public void write(Output output) {
        output.writeString(active == null ? null : active.name());
        output.writeInt(ticks);
        output.writeInt(progress.size());
        progress.forEach((tech, seconds) -> {
            output.writeString(tech.name());
            output.writeInt(seconds);
        });
    }

    public static State read(Input input) {
        String name = input.readString();
        var active = name == null ? null : Technology.valueOf(name);
        int ticks = input.readInt(), count = input.readInt();
        if (ticks < 0 || ticks >= GameConstants.TICKS_PER_SECOND || count < 0 || count > Technology.values().length)
            throw new IllegalArgumentException("Invalid research data");
        var progress = new EnumMap<Technology, Integer>(Technology.class);
        for (int i = 0; i < count; i++) {
            var tech = Technology.valueOf(input.readString());
            int seconds = input.readInt();
            if (seconds < 0 || seconds > tech.seconds || progress.put(tech, seconds) != null)
                throw new IllegalArgumentException("Invalid research progress");
        }
        for (var tech : Technology.values()) {
            if (active != tech && !progress.containsKey(tech)) continue;
            if (active == tech && progress.getOrDefault(tech, 0) == tech.seconds)
                throw new IllegalArgumentException("Research already completed");
            for (var prerequisite : tech.prerequisites)
                if (progress.getOrDefault(prerequisite, 0) != prerequisite.seconds)
                    throw new IllegalArgumentException("Missing prerequisite");
        }
        return new State(active, ticks, progress);
    }

    public void restore(State state) {
        active = state.active;
        ticks = state.ticks;
        progress.clear();
        progress.putAll(state.progress);
    }
}
