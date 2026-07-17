package com.mixfa.freq_wars.internal.logic.group;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.carrotsearch.hppc.ObjectIntHashMap;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.group.component.GroupComponent;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GroupSystem extends LogicEntitySystem implements EntityListener {
    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var groupComp = GroupComponent.mapper.get(entity);
        if (groupComp == null) return;

        for (String group : groupComp.groups)
            removeEntityFromGroup(entity, group);
    }

    private final ObjectIntHashMap<String> groups = new ObjectIntHashMap<>();

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(this);
    }

    public void addEntityToGroup(Entity ent, String group) {
        groups.putOrAdd(group, 1, 1);
        var groupComp = GroupComponent.mapper.get(ent);
        if (groupComp == null) {
            groupComp = new GroupComponent(group.intern());
            ent.add(groupComp);
            return;
        }

        groupComp.groups.add(group.intern());
    }

    public void removeEntityFromGroup(Entity ent, String group) {
        var groupComp = GroupComponent.mapper.get(ent);
        if (groupComp == null) return;

        var count = Math.max(groups.get(group) - 1, 0);
        groups.put(group, count);

        groupComp.groups.remove(group);
        if (groupComp.groups.isEmpty())
            ent.remove(GroupComponent.class);
    }

    public String[] groups() {
        return (String[]) groups.keys;
    }

    public static GroupSystem getGroupSystem(Engine engine) {
        return engine.getSystem(GroupSystem.class);
    }
}
