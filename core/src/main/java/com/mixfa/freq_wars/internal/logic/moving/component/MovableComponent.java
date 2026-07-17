package com.mixfa.freq_wars.internal.logic.moving.component;

import com.mixfa.freq_wars.internal.logic.core.DjikstraHeatMap;
import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.core.GameConstants;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class MovableComponent implements Component {
    public float speed;
    public boolean isFlying;
    public float targetX = Utils.tileToGamePosX(GameConstants.WORLD_WIDTH / 2);
    public float targetY = Utils.tileToGamePosY(GameConstants.WORLD_HEIGHT / 2);

    public boolean targetReached = false;

    public DjikstraHeatMap djikstraHeatMap;

    public MovableComponent(float speed, boolean isFlying) {
        this.speed = speed;
        this.isFlying = isFlying;
    }

    public float movedDistance(float delta) {
        return speed * delta;
    }

    public static final ComponentMapper<MovableComponent> mapper = ComponentMapper.getFor(MovableComponent.class);

    public boolean hasTarget() {
        return (targetX != 0 || targetY != 0) || djikstraHeatMap != null;
    }

    public void setTarget(float x, float y) {
        this.targetX = x;
        this.targetY = y;
        this.targetReached = false;
    }

    public void setTargetHeatMap(int[][] heatMap) {
        this.djikstraHeatMap = new DjikstraHeatMap(heatMap);
        this.targetReached = false;
    }

    public MovableComponent copy() {
        return new MovableComponent(speed, isFlying);
    }
}
