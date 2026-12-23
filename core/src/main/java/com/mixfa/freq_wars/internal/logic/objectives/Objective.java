package com.mixfa.freq_wars.internal.logic.objectives;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

import java.util.List;
import java.util.function.Predicate;

/** Ordered milestones evaluated against the live world, including restored saves. */
public record Objective(String id, String title, List<Step> steps, String completion, Destination next) {
    public Objective {
        steps = List.copyOf(steps);
        if (steps.isEmpty()) throw new IllegalArgumentException("Objective needs a goal");
    }

    public sealed interface Destination {}
    public record Focus(Entity node) implements Destination {}
    public record Deposit(ResourceType resource) implements Destination {}
    public record Recipes(ResourceType resource) implements Destination {}
    public record Topic(Technology technology) implements Destination {}
    public record Build(StructureDefinition definition) implements Destination {}

    public record Progress(boolean done, String label, String hint, Destination destination) {}
    public record Status(List<Progress> steps, String hint, boolean complete) {}

    @FunctionalInterface
    public interface Step {
        Progress evaluate(ObjectiveWorld world);

        default Step suggestWhen(Predicate<ObjectiveWorld> condition) {
            return world -> {
                var progress = evaluate(world);
                return condition.test(world) ? progress
                        : new Progress(progress.done(), progress.label(), "", progress.destination());
            };
        }
    }

    /** The final milestone is the goal. Earlier steps guide players who have not reached it yet. */
    public Status evaluate(ObjectiveWorld world) {
        var progress = steps.stream().map(step -> step.evaluate(world)).toList();
        var goal = progress.getLast();
        if (goal.done()) return new Status(progress, completion, true);
        for (var step : progress)
            if (!step.done() && !step.hint().isEmpty()) return new Status(progress, step.hint(), false);
        return new Status(progress, goal.hint(), false);
    }

    public record Mine(ResourceType resource, String label, String hint) implements Step {
        @Override public Progress evaluate(ObjectiveWorld world) {
            var miner = world.miner(resource);
            return new Progress(miner != null, label, hint, miner == null ? new Deposit(resource) : new Focus(miner));
        }
    }

    public record Line(ResourceType input, StructureType machine, String label, String buildHint, String wireHint) implements Step {
        @Override public Progress evaluate(ObjectiveWorld world) {
            var connected = world.line(input, machine);
            var node = connected != null ? connected : world.find(machine, false);
            if (node == null) return new Progress(false, label, buildHint, new Build(StructureDefinition.of(machine)));
            return new Progress(connected != null, label, wireHint, new Focus(node));
        }
    }

    public record Stock(StructureDefinition building, ResourceType resource, String label, String hint) implements Step {
        public long target(int seconds) {
            var tech = building.research;
            long remaining = tech == null ? 0 : tech.costPerSecond.getOrDefault(resource, 0L) * (tech.seconds - seconds);
            return building.price.getCosts().getOrDefault(resource, 0L) + remaining;
        }

        @Override public Progress evaluate(ObjectiveWorld world) {
            long available = world.stock(resource);
            long required = target(building.research == null ? 0 : world.research.seconds(building.research));
            boolean built = world.find(building.structure, false) != null;
            return new Progress(built || available >= required,
                    label + (built ? " supplied" : "   " + available + " / " + required), hint, new Recipes(resource));
        }
    }

    public record Research(Technology topic, String hint) implements Step {
        @Override public Progress evaluate(ObjectiveWorld world) {
            return new Progress(world.research.unlocked(topic),
                    topic.title + "   " + world.research.seconds(topic) + " / " + topic.seconds + " s",
                    world.research.active() == topic ? "Researching. Keep supplies flowing to the core." : hint,
                    new Topic(topic));
        }
    }

    public record Connect(StructureDefinition building, String hint) implements Step {
        @Override public Progress evaluate(ObjectiveWorld world) {
            var connected = world.find(building.structure, true);
            var node = connected != null ? connected : world.find(building.structure, false);
            if (node == null) return new Progress(false, "Build " + building.label, hint, new Build(building));
            return new Progress(connected != null, "Connect " + building.label,
                    "Select the structure and Shift-click the core. Keep existing production wires.", new Focus(node));
        }
    }
}
