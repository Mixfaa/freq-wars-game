package com.mixfa.freq_wars.internal.logic.position.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.NoArgsConstructor;


public class PositionComponent implements Component {
    public float x;
    public float y;
    public final PositionType positionType;

    public PositionComponent(float x, float y, PositionType positionType) {
        this.x = x;
        this.y = y;
        this.positionType = positionType;
    }

    public int tilePosX() {
        return Utils.gameToTilePosX(x);
    }

    public int tilePosY() {
        return Utils.gameToTilePosY(y);
    }

    public static PositionComponent tile(int x, int y, PositionType positionType) {
        return new PositionComponent(
                Utils.tileToGamePosX(x),
                Utils.tileToGamePosY(y),
                positionType
        );
    }

    public static PositionComponent entity(float x, float y) {
        return new PositionComponent(x, y, PositionType.DYNAMIC);
    }

    public static final ComponentMapper<PositionComponent> mapper = ComponentMapper.getFor(PositionComponent.class);
}
