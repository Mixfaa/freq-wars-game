package com.mixfa.freq_wars.internal.logic.moving;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.VelocityComponent;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import static com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent.State.*;

public class MovingSystem extends LogicIteratingSystem {
    private static final float EPSILON = 0.001f;
    private static final float MAX_GROUND_STEP = Math.min(GameConstants.TILE_WIDTH, GameConstants.TILE_HEIGHT) * 0.5f;
    private final MapSystem mapSystem;
    private final Separation separation;
    private boolean refreshSteering = true;

    public MovingSystem(MapSystem mapSystem, WorldSpatialIndex spatial) {
        super(Family.all(MovableComponent.class, PositionComponent.class).get());
        this.mapSystem = mapSystem;
        this.separation = new Separation(spatial);
    }

    @Override
    public void processLogic(float dt) {
        mapSystem.getWorldMapComponent().navigation().beginTick();
        if (refreshSteering) separation.update(getEntities());
        refreshSteering = !refreshSteering;
    }

    @Override
    public void processEntityLogic(Entity entity, float dt) {
        var p = PositionComponent.mapper.get(entity);
        var m = MovableComponent.mapper.get(entity);
        var velocity = VelocityComponent.mapper.get(entity);
        if (velocity == null) {
            velocity = new VelocityComponent();
            entity.add(velocity);
        }
        velocity.previousX = p.x;
        velocity.previousY = p.y;
        velocity.x = velocity.y = 0;
        if (m.state == IDLE || dt <= 0) return;

        var grid = mapSystem.getWorldMapComponent().navigation();
        if (!m.isFlying && m.terrain != grid) {
            m.terrain = grid;
            m.setTarget(m.targetX, m.targetY);
        }
        if (m.state == UNREACHABLE || (m.state == ARRIVED && m.arrivalRadius == 0)) return;
        if (m.state == STUCK) {
            m.setTarget(m.targetX, m.targetY);
            m.separationX = m.separationY = 0;
        }

        float desired = m.speed;
        if (m.acceleration > 0) {
            float distance = Utils.distance(p.x, p.y, m.targetX, m.targetY);
            float stoppingSpeed = (float) Math.sqrt(2 * m.acceleration * Math.max(0, distance - m.arrivalRadius));
            desired = Math.min(desired, stoppingSpeed);
            float change = m.acceleration * dt;
            desired = Math.clamp(desired, m.cruiseSpeed - change, m.cruiseSpeed + change);
        }
        m.cruiseSpeed = desired;
        advance(p, m, grid, desired * dt);
        velocity.x = (p.x - velocity.previousX) / dt;
        velocity.y = (p.y - velocity.previousY) / dt;
        if (m.state != MOVING) {
            m.cruiseSpeed = 0;
        } else if (velocity.x == 0 && velocity.y == 0 && desired > 0) {
            m.stalledSeconds += dt;
            if (m.stalledSeconds >= 0.5f) m.state = STUCK;
        } else {
            m.stalledSeconds = 0;
        }
    }

    private static void advance(PositionComponent p, MovableComponent m, NavigationGrid grid, float budget) {
        int goal = grid.tile(Utils.gameToTilePosX(m.targetX), Utils.gameToTilePosY(m.targetY));
        while (true) {
            int from = grid.tile(p.tilePosX(), p.tilePosY());
            if (!m.isFlying && !grid.reachable(from, goal)) {
                m.state = UNREACHABLE;
                return;
            }
            float remaining = Utils.distance(p.x, p.y, m.targetX, m.targetY) - m.arrivalRadius;
            if (remaining <= EPSILON) {
                m.state = ARRIVED;
                if (m.arrivalRadius == 0) {
                    p.x = m.targetX;
                    p.y = m.targetY;
                } else if (budget > 0) {
                    spreadAtTarget(p, m, grid, budget);
                }
                return;
            }
            m.state = MOVING;
            if (budget <= 0) return;

            float x = m.targetX, y = m.targetY;
            if (!m.isFlying) {
                if (m.waypoint < 0) m.waypoint = grid.requestStep(from, goal);
                if (m.waypoint == NavigationGrid.PENDING) {
                    m.state = WAITING_FOR_ROUTE;
                    return;
                }
                if (m.waypoint != goal) {
                    x = Utils.tileToGamePosX(grid.x(m.waypoint));
                    y = Utils.tileToGamePosY(grid.y(m.waypoint));
                }
            }

            float dx = x - p.x, dy = y - p.y;
            float length = (float) Math.sqrt(dx * dx + dy * dy);
            float step = Math.min(budget, remaining);
            if (!m.isFlying) step = Math.min(step, MAX_GROUND_STEP);
            if (length <= step) {
                // Reaching a waypoint spends only the distance actually travelled.
                p.x = x;
                p.y = y;
                budget -= length;
                m.waypoint = -1;
                continue;
            }

            float ax = dx / length + m.separationX;
            float ay = dy / length + m.separationY;
            float scale = step / Math.max(1f, (float) Math.sqrt(ax * ax + ay * ay));
            float nx = p.x + ax * scale, ny = p.y + ay * scale;
            if (!m.isFlying) {
                int to = grid.tile(Utils.gameToTilePosX(nx), Utils.gameToTilePosY(ny));
                // Keep the waypoint reachable even if a lateral push crosses a tile boundary.
                if (!grid.canStep(from, to) || !grid.canStep(to, m.waypoint)) {
                    nx = p.x + dx * (step / length);
                    ny = p.y + dy * (step / length);
                }
            }
            if (nx == p.x && ny == p.y) return;
            p.x = nx;
            p.y = ny;
            budget -= step;
        }
    }

    /** Keep steering during an attack so incoming units can spread around the target. */
    private static void spreadAtTarget(PositionComponent p, MovableComponent m, NavigationGrid grid, float budget) {
        float dx = p.x - m.targetX;
        float dy = p.y - m.targetY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float step = Math.min(budget, MAX_GROUND_STEP);
        if (distance < m.arrivalRadius * 0.5f) {
            // Escape exact overlap, where the existing falloff function deals no damage.
            float away = Math.min(step, m.arrivalRadius * 0.5f - distance);
            if (distance == 0) dx = away;
            else {
                dx += dx / distance * away;
                dy += dy / distance * away;
            }
        } else if (m.separationX != 0 || m.separationY != 0) {
            dx += m.separationX * step;
            dy += m.separationY * step;
            float length = (float) Math.sqrt(dx * dx + dy * dy);
            if (length > m.arrivalRadius) {
                dx *= m.arrivalRadius / length;
                dy *= m.arrivalRadius / length;
            }
        } else return;
        float nx = m.targetX + dx;
        float ny = m.targetY + dy;
        if (m.isFlying || grid.canStep(grid.tile(p.tilePosX(), p.tilePosY()),
                grid.tile(Utils.gameToTilePosX(nx), Utils.gameToTilePosY(ny)))) {
            p.x = nx;
            p.y = ny;
        }
    }
}
