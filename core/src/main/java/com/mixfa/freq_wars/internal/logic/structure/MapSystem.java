package com.mixfa.freq_wars.internal.logic.structure;

import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;

import com.badlogic.ashley.core.*;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

@Slf4j
public class MapSystem extends EntitySystem implements EntityListener, InitializableSystem {
    @Getter
    private final WorldMapComponent worldMapComponent = new WorldMapComponent();

    public WorldMapTile[][] getWorldMap() {
        return worldMapComponent.worldMap;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(Family.all(StructureComponent.class, PositionComponent.class).get(), this);
        super.addedToEngine(engine);
    }

    public boolean canDeployOnTile(int x, int y) {
        var world = worldMapComponent.worldMap;
        return x >= 0 && x < world.length && y >= 0 && y < world[x].length
                && world[x][y].canPlaceStructure();
    }

    public void checkTileForDeployment(int x, int y) {
        if (!canDeployOnTile(x, y))
            throw new GameException("Cannot deploy structure at " + x + ", " + y);
    }

    public WorldStatus getStatus(int x, int y) {
        Utils.checkPos(x, y);
        var tile = worldMapComponent.worldMap[x][y];
        var entity = findEntity(x, y);
        return new WorldStatus(x, y, tile.isEmpty() && entity == null, tile.isEmpty(), entity == null, tile, entity);
    }

    public Entity findEntity(int x, int y, Predicate<Entity> filter) {
        var entity = findEntity(x, y);
        return entity != null && filter.test(entity) ? entity : null;
    }

    public Entity findEntity(int x, int y) {
        var tile = worldMapComponent.worldMap[x][y];
        if (tile instanceof WorldMapTile.EntityContainer entityContainer)
            return entityContainer.entity();

        return null;
    }

    public Set<Entity> findStructuresAround(int x, int y, int radius, boolean findFirst, Predicate<Entity> filter) {
        var entities = new HashSet<Entity>();

        int startX = Math.max(0, x - radius);
        int endX = Math.min(GameConstants.WORLD_WIDTH - 1, x + radius);
        int startY = Math.max(0, y - radius);
        int endY = Math.min(GameConstants.WORLD_HEIGHT - 1, y + radius);

        for (int checkX = startX; checkX <= endX; checkX++) {
            for (int checkY = startY; checkY <= endY; checkY++) {
                if (checkX == x && checkY == y)
                    continue;

                var tile = worldMapComponent.worldMap[checkX][checkY];
                if (!(tile instanceof WorldMapTile.EntityContainer container))
                    continue;

                var entity = container.entity();
                if (entity == null)
                    continue;

                if (!filter.test(entity))
                    continue;

                entities.add(entity);
                if (findFirst)
                    return entities;
            }
        }

        return entities;
    }


    public void removeStructure(int x, int y) {
        var tile = worldMapComponent.worldMap[x][y];
        if (tile instanceof WorldMapTile.EntityContainer container) {
            var ent = container.entity();
            if (ent == null)
                return;

            if (Flags.hasFlag(ent.flags, Flags.CLOUD_STORAGE))
                throw new GameException("The storage core cannot be removed");
            var structure = StructureComponent.mapper.get(ent);
            getEngine().removeEntity(ent);
            var inventory = getEngine().getSystem(StructureSystem.class);
            if (inventory != null && structure != null)
                inventory.events.publish(new GameEvent.StructureRemoved(Flags.extractId(ent.flags), structure.type));
        }

    }


    private void addRemoveEntity(Entity entity, boolean remove) {
        var posComp = PositionComponent.mapper.get(entity);
        if (posComp == null || posComp.positionType != PositionType.STATIC)
            return;

        for (Vector2i position : posComp.positions()) {
            var tilePosX = position.x();
            var tilePosY = position.y();

            var tile = worldMapComponent.worldMap[tilePosX][tilePosY];
            if (tile instanceof WorldMapTile.EntityContainerControl entityContainer) {
                entityContainer.set(remove ? null : entity);
            } else
                log.warn("Tile on {} {} is not entity container", tilePosX, tilePosY);
        }
    }

    @Override
    public void entityAdded(Entity entity) {
        addRemoveEntity(entity, false);
    }

    @Override
    public void entityRemoved(Entity entity) {
        addRemoveEntity(entity, true);
    }

    @Override
    public void initialize(int seed) {
        WorldGenerator.generateWorld(worldMapComponent, seed);
    }
}