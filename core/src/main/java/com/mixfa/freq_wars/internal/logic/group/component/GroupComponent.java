package com.mixfa.freq_wars.internal.logic.group.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor
public class GroupComponent implements Component {
    public Set<String> groups = new HashSet<>();

    public GroupComponent(String group) {
        this.groups.add(group);
    }

    public static final ComponentMapper<GroupComponent> mapper = ComponentMapper.getFor(GroupComponent.class);
}
