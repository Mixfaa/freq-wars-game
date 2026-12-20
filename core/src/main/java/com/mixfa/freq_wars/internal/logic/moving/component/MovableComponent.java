package com.mixfa.freq_wars.internal.logic.moving.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;

public class MovableComponent implements Component {
    public enum State { IDLE, WAITING_FOR_ROUTE, MOVING, ARRIVED, UNREACHABLE, STUCK }

    public static final ComponentMapper<MovableComponent> mapper = ComponentMapper.getFor(MovableComponent.class);
    public float speed;
    public boolean isFlying;
    /** Zero keeps the original instantaneous acceleration. */
    public float acceleration;
    public float arrivalRadius;
    public float targetX, targetY;
    public State state = State.IDLE;

    // Local navigation progress only. Never retain a cache entry that can be evicted.
    public transient NavigationGrid terrain;
    public transient int waypoint = -1;
    public transient float cruiseSpeed;
    public transient float separationX, separationY;
    public transient float stalledSeconds;

    public MovableComponent(float speed, boolean isFlying) {
        this.speed = speed;
        this.isFlying = isFlying;
    }

    public void setTarget(float x, float y) {
        targetX = x;
        targetY = y;
        waypoint = -1;
        stalledSeconds = 0;
        state = State.MOVING;
    }

    public MovableComponent copy() {
        var copy = new MovableComponent(speed, isFlying);
        copy.acceleration = acceleration;
        copy.arrivalRadius = arrivalRadius;
        return copy;
    }
}
