package com.mixfa.freq_wars.internal.logic.position.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.utils.RectanglePositionsIterable;
import com.mixfa.freq_wars.internal.utils.Utils;

public class PositionComponent implements Component {
    public float x;
    public float y;
    public float width;
    public float height;
    public final PositionType positionType;

    public PositionComponent(float x, float y, PositionType positionType) {
        this.x = x;
        this.y = y;
        this.width = GameConstants.TILE_WIDTH;
        this.height = GameConstants.TILE_HEIGHT;
        this.positionType = positionType;
    }


    public PositionComponent(float x, float y, float width, float height, PositionType positionType) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.positionType = positionType;
    }

    public RectanglePositionsIterable positions() {
        return new RectanglePositionsIterable(
                tilePosX(),
                tilePosY(),
                Utils.gameToTilePosX(width),
                Utils.gameToTilePosY(height)
        );
    }

    public int tilePosX() {
        return Utils.gameToTilePosX(x);
    }

    public int tilePosY() {
        return Utils.gameToTilePosY(y);
    }

    public static PositionComponent tile(int x, int y, int width, int height, PositionType positionType) {
        return new PositionComponent(
                Utils.tileToGamePosX(x),
                Utils.tileToGamePosY(y),
                width * GameConstants.TILE_WIDTH,
                height * GameConstants.TILE_HEIGHT,
                positionType
        );
    }

    public static PositionComponent tile(int x, int y, PositionType positionType) {
        return new PositionComponent(
                Utils.tileToGamePosX(x),
                Utils.tileToGamePosY(y),
                GameConstants.TILE_WIDTH,
                GameConstants.TILE_HEIGHT,
                positionType
        );
    }

    public static PositionComponent entity(float x, float y) {
        return new PositionComponent(x, y, PositionType.DYNAMIC);
    }

    public static final ComponentMapper<PositionComponent> mapper = ComponentMapper.getFor(PositionComponent.class);
}