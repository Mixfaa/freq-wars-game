package com.mixfa.freq_wars.internal.logic.structure.component;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Color;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;

import java.util.Map;
import java.util.Objects;

public sealed interface WorldMapTile {
    static EmptyTile empty() {
        return new EmptyTile();
    }

    static WorldMapTile obstacle() {
        return Obstacle.instance;
    }

    static WorldMapTile enemySpawner() {
        return EnemySpawner.instance;
    }

    static OreDeposit oreDeposit(ResourceType resourceType, float amountSpeedMultipler) {
        return new OreDeposit(resourceType, amountSpeedMultipler);
    }

    Color color();

    default boolean canPlaceStructure() {
        return isEmpty();
    }

    default void checkCanPlaceStructure() {
        if (!canPlaceStructure())
            throw new GameException("Cannot place structure here");
    }

    default boolean isEmpty() {
        return false;
    }

    default boolean isObstacle() {
        return false;
    }

    default boolean isEnemySpawner() {
        return false;
    }

    default boolean isOreDeposit() {
        return false;
    }

    interface EntityContainer {
        Entity entity();
    }

    interface EntityContainerControl {
        void set(Entity ent);

        void remove();
    }

    final class EmptyTile implements WorldMapTile, EntityContainer, EntityContainerControl {
        private static final Color color = new Color(0.1f, 0.1f, 0.15f, 1);
        public Entity entity = null;

        @Override
        public Color color() {
            return color;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean canPlaceStructure() {
            return entity == null;
        }

        @Override
        public Entity entity() {
            return entity;
        }

        @Override
        public void set(Entity ent) {
            this.entity = ent;
        }

        @Override
        public void remove() {
            this.entity = null;
        }
    }

    enum Obstacle implements WorldMapTile {
        instance;
        private static final Color color = new Color(0.35f, 0.35f, 0.35f, 1);

        @Override
        public Color color() {
            return color;
        }

        @Override
        public boolean isObstacle() {
            return true;
        }
    }

    enum EnemySpawner implements WorldMapTile {
        instance;

        private static final Color color = new Color(0.35f, 0.1f, 0.1f, 1);

        @Override
        public Color color() {
            return color;
        }

        @Override
        public boolean isEnemySpawner() {
            return true;
        }
    }

    final class OreDeposit implements WorldMapTile, EntityContainer, EntityContainerControl {
        public Entity entity = null;
        private static final Map<ResourceType, Color> baseColors =
                Map.of(
                        ResourceType.HARDWARE_SCRAP, new Color(0.8f, 0.2f, 0.2f, 1),
                        ResourceType.RAW_TRAFFIC, new Color(0.2f, 0.2f, 0.8f, 1),
                        ResourceType.EXECUTABLE_CODE, new Color(0.2f, 0.8f, 0.2f, 1),
                        ResourceType.CRYPTO_HASH, new Color(0.8f, 0.8f, 0.2f, 1),
                        ResourceType.SEALED_IDENTITIES, new Color(0.8f, 0.2f, 0.8f, 1)
                );

        public final ResourceType oreType;
        public final float amountSpeedMultiplier;
        private final Color color;

        public OreDeposit(ResourceType oreType, float amountSpeedMultiplier) {
            this.oreType = oreType;
            this.amountSpeedMultiplier = amountSpeedMultiplier;
            this.color = calculateColor(oreType, amountSpeedMultiplier);
        }

        private static Color calculateColor(ResourceType oreType, float amount) {
            Color base = baseColors.getOrDefault(oreType.uninfected(), Color.WHITE);
            float factor = 0.3f + 0.7f * ((amount - 0.5f) / 1.5f);
            return new Color(base.r * factor, base.g * factor, base.b * factor, 1f);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (OreDeposit) obj;
            return Objects.equals(this.oreType, that.oreType) &&
                    Float.floatToIntBits(this.amountSpeedMultiplier) == Float.floatToIntBits(that.amountSpeedMultiplier) &&
                    Objects.equals(this.color, that.color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(oreType, amountSpeedMultiplier, color);
        }

        @Override
        public String toString() {
            return "OreDeposit[" +
                    "oreType=" + oreType + ", " +
                    "amountSpeedMultiplier=" + amountSpeedMultiplier + ", " +
                    "color=" + color + ']';
        }

        @Override
        public boolean canPlaceStructure() {
            return entity == null;
        }

        @Override
        public Color color() {
            return color;
        }

        @Override
        public Entity entity() {
            return entity;
        }

        @Override
        public void set(Entity ent) {
            this.entity = ent;
        }

        @Override
        public void remove() {
            this.entity = null;
        }
    }
}