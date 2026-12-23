package com.mixfa.freq_wars.internal.logic.project;

import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.enemy.EnemySystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.structure.District;
import com.mixfa.freq_wars.internal.logic.structure.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;

@RequiredArgsConstructor
public class AscensionSystem extends LogicEntitySystem implements InitializableSystem {
    public static final int DEFENSE_SECONDS = 120;
    private static final int SECOND = GameConstants.TICKS_PER_SECOND;
    private static final Map<ResourceType, Long> UPLOAD = Map.of(
            RAW_TRAFFIC, 100L, EXECUTABLE_CODE, 30L, CRYPTO_HASH, 12L, SEALED_IDENTITIES, 4L);

    @RequiredArgsConstructor
    public enum Phase {
        FRAME("Build the mainframe", 0, Map.of(HARDWARE_SCRAP, 5000L, METADATA, 2000L, PLATE, 500L)),
        NETWORK("Link the districts", 2, Map.of(EXECUTABLE_CODE, 3000L, COMPILED_SCRIPT, 800L, CIRCUIT_BOARD, 250L)),
        QUANTUM("Assemble the quantum array", 4, Map.of(CRYPTO_HASH, 6000L, MALWARE, 1000L, QUANTUM_CORE, 100L)),
        MINDS("Reconstruct the collective", 4, Map.of(SEALED_IDENTITIES, 4000L, DECRYPTED_MINDS, 1500L)),
        READY("Launch upload", 4, UPLOAD),
        DEFENSE("Defend the upload", 4, UPLOAD),
        COMPLETE("Ascension complete", 0, Map.of());

        public final String title;
        public final int sites;
        public final Map<ResourceType, Long> costs;
    }

    public record Progress(Phase phase, int ticks) {
        public Progress {
            if (phase == null || ticks < 0 || ticks >= DEFENSE_SECONDS * SECOND
                    || (phase != Phase.DEFENSE && ticks != 0))
                throw new IllegalArgumentException("Invalid Ascension progress");
        }
    }

    private final CloudStorageSystem storage;
    private final StructureSystem inventory;
    private final EnemySystem enemies;
    private Phase phase = Phase.FRAME;
    private int ticks;

    public Progress progress() { return new Progress(phase, ticks); }
    public Phase phase() { return phase; }
    public int seconds() { return ticks / SECOND; }

    public void restore(Progress progress) {
        phase = progress.phase();
        ticks = progress.ticks();
    }

    @Override
    public void initialize(int seed) {
        restore(new Progress(Phase.FRAME, 0));
    }

    public int online() {
        int count = 0;
        for (var district : District.values())
            if (OutpostComponent.online(getEngine(), district)) count++;
        return count;
    }

    public boolean ready() {
        var research = getEngine().getSystem(ResearchSystem.class);
        if (research != null && !research.unlocked(Technology.ASCENSION)) return false;
        if (phase == Phase.COMPLETE || phase == Phase.DEFENSE || online() < phase.sites) return false;
        var stock = storage.resourcesUnsafe();
        return phase.costs.entrySet().stream().allMatch(e -> stock.getOrDefault(e.getKey(), 0L) >= e.getValue());
    }

    public void advance() {
        if (!ready()) return;
        // The upload pays on simulation ticks, including its first tick after unfreezing.
        if (phase != Phase.READY && !inventory.tryTakeMulti(phase.costs, storage.getCloudStorageEntity())) return;
        phase = Phase.values()[phase.ordinal() + 1];
        inventory.events.publish(new GameEvent.ProjectAdvanced(phase));
    }

    @Override
    public void processLogic(float deltaTime) {
        if (phase != Phase.DEFENSE) return;
        if (online() < phase.sites) {
            interrupt("An outpost went offline");
            return;
        }
        if (ticks % SECOND == 0) {
            if (!inventory.tryTakeMulti(UPLOAD, storage.getCloudStorageEntity())) {
                interrupt("Core supplies ran out");
                return;
            }
            if (seconds() % 20 == 0) enemies.spawnWave();
        }
        if (++ticks == DEFENSE_SECONDS * SECOND) {
            phase = Phase.COMPLETE;
            ticks = 0;
            inventory.events.publish(new GameEvent.ProjectAdvanced(phase));
        }
    }

    private void interrupt(String reason) {
        ticks = 0;
        phase = Phase.READY;
        inventory.events.publish(new GameEvent.UploadInterrupted(reason));
    }
}
