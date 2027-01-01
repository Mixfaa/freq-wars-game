package com.mixfa.freq_wars.internal.logic.events;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.project.AscensionSystem.Phase;
import com.mixfa.freq_wars.internal.logic.weapon.Weapon;

import java.util.Optional;

public sealed interface GameEvent {
    value record StructureBuilt(Entity entity, int id, StructureType type, int x, int y) implements GameEvent {}
    value record StructureRemoved(int id, StructureType type) implements GameEvent {}
    value record StructureConnected(int firstId, int secondId) implements GameEvent {}
    value record StructureDisconnected(int firstId, int secondId) implements GameEvent {}
    value record PacketTransferred(Entity source, Entity destination, Optional<ResourceType> resourceType) implements GameEvent {}
    value record Produced(int id, ResourceType resource, long amount) implements GameEvent {}
    value record Spent(int id, ResourceType resource, long amount) implements GameEvent {}
    value record Burned(ResourceType resource, long amount, Optional<Entity> entity) implements GameEvent {
        public Burned(ResourceType resource, long amount, Entity entity) {
            this(resource, amount, Optional.ofNullable(entity));
        }

        public Burned(ResourceType resource, long amount) {
            this(resource, amount, Optional.empty());
        }
    }
    value record Researched(Technology topic) implements GameEvent {}
    value record ProjectAdvanced(Phase phase) implements GameEvent {}
    value record UploadInterrupted(String reason) implements GameEvent {}
    value record EmissionWaveTriggered(int waveNumber, float emission, float nextLimit, int spawnerX, int spawnerY) implements GameEvent {
        public static final int NO_SPAWNER = -1;

        public EmissionWaveTriggered(int waveNumber, float emission, float nextLimit) {
            this(waveNumber, emission, nextLimit, NO_SPAWNER, NO_SPAWNER);
        }

        public boolean hasSpawner() {
            return spawnerX >= 0 && spawnerY >= 0;
        }
    }
    value record AttackRequest(long tick) implements GameEvent {}
    value record WeaponUsed(Entity attacker, Weapon weapon) implements GameEvent {}
    value record WeaponHit(float x, float y, float damage, boolean disabled) implements GameEvent {}
    value record PlayerRespawned(Entity player) implements GameEvent {}
    value record ExceptionOccurred(Throwable ex , Optional<Entity> entity) implements GameEvent {};
}
