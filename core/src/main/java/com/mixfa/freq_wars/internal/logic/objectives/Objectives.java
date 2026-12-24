package com.mixfa.freq_wars.internal.logic.objectives;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

import java.util.List;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR;
import static com.mixfa.freq_wars.internal.logic.core.StructureDefinition.SOLAR;
import static com.mixfa.freq_wars.internal.logic.objectives.Objective.*;

public final class Objectives {
    private Objectives() {}

    public static final Objective FIRST_SOLAR = new Objective("first_solar", "First solar array", Objectives::firstSolar,
            "Solar connected! +" + SOLAR.ratedGeneration() + " kW during daylight.", new Topic(Technology.STORAGE));

    public static long requiredStock(StructureDefinition building, ResourceType resource, int researchSeconds) {
        var tech = building.research;
        long remaining = tech == null ? 0 : tech.costPerSecond.getOrDefault(resource, 0L) * (tech.seconds - researchSeconds);
        return building.price.getCosts().getOrDefault(resource, 0L) + remaining;
    }

    private static Progress stock(ObjectiveWorld world, ResourceType resource, String label, String hint, boolean built) {
        long available = world.stock(resource);
        long required = requiredStock(SOLAR, resource, world.research.seconds(SOLAR.research));
        return new Progress(built || available >= required,
                label + (built ? " supplied" : "   " + available + " / " + required), hint, new Recipes(resource));
    }

    private static List<Progress> firstSolar(ObjectiveWorld world) {
        var connectedSolar = world.find(SOLAR.structure, true);
        var solar = connectedSolar != null ? connectedSolar : world.find(SOLAR.structure, false);
        var wire = stock(world, WIRE, "Wire in core",
                "Choose DRAW_WIRE on the CPU. Targets include research and construction.", solar != null);
        var plates = stock(world, PLATE, "Plates in core", "Switch the CPU to PRESS_PLATES.", solar != null);
        boolean needsProduction = !wire.done() || !plates.done();
        var miner = world.miner(HARDWARE_SCRAP);
        var connected = world.line(HARDWARE_SCRAP, PROCESSOR);
        var processor = connected != null ? connected : world.find(PROCESSOR, false);
        var topic = SOLAR.research;
        return List.of(
                new Progress(miner != null, "Find scrap deposit",
                        needsProduction ? "Click Find, press 1 and choose Mine and distribute." : "",
                        miner == null ? new Deposit(HARDWARE_SCRAP) : new Focus(miner)),
                new Progress(connected != null, "Drill > CPU > core", !needsProduction ? "" : processor == null
                        ? "Select a free tile. Press 2 and choose Store inputs and distribute products."
                        : "Select drill, Shift-click CPU. Select CPU, Shift-click core. Skip existing links.",
                        processor == null ? new Build(StructureDefinition.of(PROCESSOR)) : new Focus(processor)),
                wire, plates,
                new Progress(world.research.unlocked(topic),
                        topic.title + "   " + world.research.seconds(topic) + " / " + topic.seconds + " s",
                        world.research.active() == topic ? "Researching. Keep supplies flowing to the core."
                                : "Select Solar energy above and start research.", new Topic(topic)),
                new Progress(connectedSolar != null, (solar == null ? "Build " : "Connect ") + SOLAR.label,
                        solar == null ? "Select a free tile. Press B and choose Solar array."
                                : "Select the structure and Shift-click the core. Keep existing production wires.",
                        solar == null ? new Build(SOLAR) : new Focus(solar)));
    }
}
