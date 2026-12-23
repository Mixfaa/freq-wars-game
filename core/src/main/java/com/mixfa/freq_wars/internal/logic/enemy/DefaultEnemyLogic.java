package com.mixfa.freq_wars.internal.logic.enemy;

import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.logic.LogicContext;
import com.mixfa.freq_wars.internal.logic.logic.LogicContext.StructureInfo;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.visibility.NetworkEmission;

public final class DefaultEnemyLogic implements EnemyLogic {
    private static final float KEEP_TARGET_BONUS = 12;
    private static final float DAMAGE_BONUS = 15;
    private static final float COST_PER_TILE = 2;

    @Override
    public StructureInfo selectTarget(PositionComponent position,
                                      boolean flying,
                                      NavigationGrid grid,
                                      LogicContext context,
                                      StructureInfo current) {
        var game = GameCtx.instance();
        var workload = game == null ? null : game.getWorkloadProvider();
        int start = grid.tile(position.tilePosX(), position.tilePosY());
        var candidates = context.structureInfoList();
        StructureInfo best = null;
        float bestScore = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < candidates.size(); i++) {
            var target = candidates.get(i);

            if (!target.isHealthy()) continue;
            if (!flying && !grid.reachable(start, grid.tile(target.tileX, target.tileY))) continue;

            // Estimate route length without constructing a field for every candidate.
            float dx = Math.abs(position.x - target.x) / GameConstants.TILE_WIDTH;
            float dy = Math.abs(position.y - target.y) / GameConstants.TILE_HEIGHT;
            float distance = flying ? (float) Math.sqrt(dx * dx + dy * dy)
                : Math.max(dx, dy) + 0.4f * Math.min(dx, dy);
            float damage = 1f - target.health.health / target.health.maxHealth;

            // One emission point offsets half a tile of distance.
            float emission = workload == null ? 0 : NetworkEmission.calculateEmission(target.entity, workload);
            float score = value(target.type) + emission + DAMAGE_BONUS * damage - COST_PER_TILE * distance;
            if (target == current) score += KEEP_TARGET_BONUS;
            if (score > bestScore || (score == bestScore && target == current)) {
                bestScore = score;
                best = target;
            }
        }
        return best;
    }

    private static int value(StructureType type) {
        return switch (type) {
            case CLOUD_STORAGE -> 100;
            case JAMMER, PORTABLE_JAMMER -> 90;
            case RADAR -> 75;
            case HEALER -> 70;
            case PROCESSOR -> 60;
            case TRANSMITTER -> 50;
            case MINER -> 30;
            case OUTPOST -> 85;
            case DATABASE -> 40;
            case SOLAR_ARRAY, BATTERY, FUSION_REACTOR -> 65;
        };
    }
}
