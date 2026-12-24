package com.mixfa.freq_wars.internal.logic.objectives;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

import java.util.List;
import java.util.function.Function;

/** Ordered milestones evaluated against the live world, including restored saves. */
public record Objective(String id, String title, Function<ObjectiveWorld, List<Progress>> milestones,
                        String completion, Destination next) {
    public sealed interface Destination {}
    public record Focus(Entity node) implements Destination {}
    public record Deposit(ResourceType resource) implements Destination {}
    public record Recipes(ResourceType resource) implements Destination {}
    public record Topic(Technology technology) implements Destination {}
    public record Build(StructureDefinition definition) implements Destination {}

    public record Progress(boolean done, String label, String hint, Destination destination) {}
    public record Status(List<Progress> steps, String hint, boolean complete) {}

    /** The final milestone is the goal. Earlier steps guide players who have not reached it yet. */
    public Status evaluate(ObjectiveWorld world) {
        var progress = List.copyOf(milestones.apply(world));
        var goal = progress.getLast();
        if (goal.done()) return new Status(progress, completion, true);
        for (var step : progress)
            if (!step.done() && !step.hint().isEmpty()) return new Status(progress, step.hint(), false);
        return new Status(progress, goal.hint(), false);
    }
}
