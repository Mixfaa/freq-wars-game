package com.mixfa.freq_wars.internal.logic.task.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.mixfa.freq_wars.api.enumeration.ResourceType;

import java.util.HashMap;
import java.util.Map;


public class TaskComponent implements Component {
    public final Map<ResourceType, Long> task;
    public final Map<ResourceType, Long> progress = new HashMap<>();

    public boolean isTargetAchieved() {
        for (Map.Entry<ResourceType, Long> taskPart : task.entrySet()) {
            var taskPartProgress = progress.getOrDefault(taskPart.getKey(), 0L);
            if (taskPartProgress < taskPart.getValue())
                return false;
        }
        return true;
    }

    public TaskComponent(final Map<ResourceType, Long> task) {
        this.task = new HashMap<>(task);
    }

    public static final ComponentMapper<TaskComponent> mapper = ComponentMapper.getFor(TaskComponent.class);
}