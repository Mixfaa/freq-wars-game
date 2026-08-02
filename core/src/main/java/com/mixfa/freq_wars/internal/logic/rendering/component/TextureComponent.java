package com.mixfa.freq_wars.internal.logic.rendering.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import lombok.AllArgsConstructor;


@AllArgsConstructor
public class TextureComponent implements Component {
    public TextureRegion region;
    public final AtlasManagerSystem.Texture texture;

    public static final ComponentMapper<TextureComponent> mapper = ComponentMapper.getFor(TextureComponent.class);
}
