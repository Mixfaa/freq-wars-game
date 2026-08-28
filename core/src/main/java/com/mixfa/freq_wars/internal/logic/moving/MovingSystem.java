package com.mixfa.freq_wars.internal.logic.moving;

import java.util.List;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.DjikstraHeatMap;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.WorldGenerator;
import com.mixfa.freq_wars.internal.utils.Utils;

public class MovingSystem extends LogicIteratingSystem {
    private final MapSystem mapSystem;

    public MovingSystem(MapSystem mapSystem) {
        super(Family.all(MovableComponent.class, PositionComponent.class).get());
        this.mapSystem = mapSystem;
    }

    private void processFlyingEntity(
            PositionComponent positionComp, MovableComponent movableComp,
            float movedDist,
            float targetX,
            float targetY) {
        var dx = targetX - positionComp.x;
        var dy = targetY - positionComp.y;

        var distanceSq = dx * dx + dy * dy;

        if ((movedDist * movedDist) >= distanceSq) {
            positionComp.x = targetX;
            positionComp.y = targetY;
            movableComp.targetReached = true;
        } else {
            var distance = Math.sqrt(distanceSq);
            var dirX = dx / distance;
            var dirY = dy / distance;

            positionComp.x = (float) (positionComp.x + dirX * movedDist);
            positionComp.y = (float) (positionComp.y + dirY * movedDist);
        }
    }

    private void processNonflyingEntity(PositionComponent positionComp, MovableComponent movableComp, float movedDist) {
        if (movableComp.djikstraHeatMap == null)
            movableComp.djikstraHeatMap = new DjikstraHeatMap(WorldGenerator.generateDjikstraMap(
                    mapSystem.getWorldMapComponent().worldMap,
                    List.of(Utils.gameToTilePos(movableComp.targetX, movableComp.targetY))));

        int currentTileX = positionComp.tilePosX();
        int currentTileY = positionComp.tilePosY();

        if (movableComp.djikstraHeatMap.targetX == 0 && movableComp.djikstraHeatMap.targetY == 0)
            movableComp.djikstraHeatMap.findNextTarget(currentTileX, currentTileY);

        var stepTargetX = movableComp.djikstraHeatMap.targetX;
        var stepTargetY = movableComp.djikstraHeatMap.targetY;

        var dx = stepTargetX - positionComp.x;
        var dy = stepTargetY - positionComp.y;

        var distanceSq = dx * dx + dy * dy;

        // Arrived at current target tile center: select the next tile to target
        if (distanceSq < 0.1f) {
            positionComp.x = stepTargetX;
            positionComp.y = stepTargetY;

            currentTileX = positionComp.tilePosX();
            currentTileY = positionComp.tilePosY();
            movableComp.djikstraHeatMap.findNextTarget(currentTileX, currentTileY);
            stepTargetX = movableComp.djikstraHeatMap.targetX;
            stepTargetY = movableComp.djikstraHeatMap.targetY;

            dx = stepTargetX - positionComp.x;
            dy = stepTargetY - positionComp.y;
            distanceSq = dx * dx + dy * dy;
        }

        if (distanceSq > 0f) {
            var distance = Math.sqrt(distanceSq);

            if (movedDist >= distance) {
                positionComp.x = stepTargetX;
                positionComp.y = stepTargetY;
            } else {
                var dirX = dx / distance;
                var dirY = dy / distance;
                positionComp.x = (float) (positionComp.x + dirX * movedDist);
                positionComp.y = (float) (positionComp.y + dirY * movedDist);
            }
        }
        dx = movableComp.targetX - positionComp.x;
        dy = movableComp.targetY - positionComp.y;

        var globalTargetDistanceSq = dx * dx + dy * dy;

        if (globalTargetDistanceSq < 0.1f)
            movableComp.targetReached = true;

    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var positionComp = PositionComponent.mapper.get(entity);
        var movableComp = MovableComponent.mapper.get(entity);
        if (movableComp.targetReached)
            return;

        var movedDist = movableComp.movedDistance(deltaTime);
        var targetX = movableComp.targetX;
        var targetY = movableComp.targetY;

        if (targetX == 0 && targetY == 0) {
            movableComp.targetReached = true;
            return;
        }

        if (movableComp.isFlying)
            processFlyingEntity(positionComp, movableComp, movedDist, targetX, targetY);
        else
            processNonflyingEntity(positionComp, movableComp, movedDist);
    }
}