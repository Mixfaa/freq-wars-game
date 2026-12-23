package com.mixfa.freq_wars.internal.logic.objectives;

import com.mixfa.freq_wars.api.enumeration.Technology;
import java.util.List;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR;
import static com.mixfa.freq_wars.internal.logic.core.StructureDefinition.SOLAR;
import static com.mixfa.freq_wars.internal.logic.objectives.Objective.*;

public final class Objectives {
    private Objectives() {}

    private static final Stock WIRE_TARGET = new Stock(SOLAR, WIRE, "Wire in core",
            "Choose DRAW_WIRE on the CPU. Targets include research and construction.");
    private static final Stock PLATE_TARGET = new Stock(SOLAR, PLATE, "Plates in core",
            "Switch the CPU to PRESS_PLATES.");

    private static boolean needsProduction(ObjectiveWorld world) {
        int seconds = world.research.seconds(SOLAR.research);
        return (world.stock(WIRE) < WIRE_TARGET.target(seconds) || world.stock(PLATE) < PLATE_TARGET.target(seconds))
                && world.find(SOLAR.structure, false) == null;
    }

    public static final Objective FIRST_SOLAR = new Objective("first_solar", "First solar array", List.of(
            new Mine(HARDWARE_SCRAP, "Find scrap deposit", "Click Find, press 1 and choose Mine and distribute.")
                    .suggestWhen(Objectives::needsProduction),
            new Line(HARDWARE_SCRAP, PROCESSOR, "Drill > CPU > core",
                    "Select a free tile. Press 2 and choose Store inputs and distribute products.",
                    "Select drill, Shift-click CPU. Select CPU, Shift-click core. Skip existing links.")
                    .suggestWhen(Objectives::needsProduction),
            WIRE_TARGET, PLATE_TARGET,
            new Research(SOLAR.research, "Select Solar energy above and start research."),
            new Connect(SOLAR, "Select a free tile. Press B and choose Solar array.")
    ), "Solar connected! +" + SOLAR.ratedGeneration() + " kW during daylight.", new Topic(Technology.STORAGE));
}
