package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.model.Structure;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructureComponent implements Component {
    public final Structure structure;

    public static final ComponentMapper<StructureComponent> mapper = ComponentMapper.getFor(StructureComponent.class);
}
