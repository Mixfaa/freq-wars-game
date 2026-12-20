package com.mixfa.freq_wars.internal.logic.group.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class NameComponent implements Component {
    public String name;

    public static NameComponent named(String name) {
        return new NameComponent(name);
    }

    public static final ComponentMapper<NameComponent> mapper = ComponentMapper.getFor(NameComponent.class);


}