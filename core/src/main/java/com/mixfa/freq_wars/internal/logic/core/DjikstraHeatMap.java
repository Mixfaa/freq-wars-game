package com.mixfa.freq_wars.internal.logic.core;


import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DjikstraHeatMap {

    private final int[][] djikstraTargetHeatMap;
    public float targetX = 0;
    public float targetY = 0;

    public void findNextTarget(int currentTileX, int currentTileY) {
        int bestX = currentTileX;
        int bestY = currentTileY;
        int minHeat = djikstraTargetHeatMap[currentTileX][currentTileY];

        for (int[] dir : Utils.ALL_DIRECTIONS) {
            int checkX = currentTileX + dir[0];
            int checkY = currentTileY + dir[1];

            if (checkX >= 0 && checkX < GameConstants.WORLD_WIDTH && checkY >= 0 && checkY < GameConstants.WORLD_HEIGHT) {
                int neighborHeat = djikstraTargetHeatMap[checkX][checkY];

                if (neighborHeat != -1 && (minHeat == -1 || neighborHeat < minHeat)) {
                    // Prevent cutting corners of obstacles when walking diagonally
                    if (dir[0] != 0 && dir[1] != 0) {
                        int heat1 = djikstraTargetHeatMap[currentTileX + dir[0]][currentTileY];
                        int heat2 = djikstraTargetHeatMap[currentTileX][currentTileY + dir[1]];
                        if (heat1 == -1 || heat2 == -1)
                            continue;
                    }
                    minHeat = neighborHeat;
                    bestX = checkX;
                    bestY = checkY;
                }
            }
        }

        targetX = Utils.tileToGamePosX(bestX);
        targetY = Utils.tileToGamePosY(bestY);
    }
}
