package com.mixfa.freq_wars.internal.logic.group.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import lombok.AllArgsConstructor;

import static com.mixfa.freq_wars.internal.utils.Utils.faker;

@AllArgsConstructor
public class NameComponent implements Component {
    public String name;

    public static NameComponent named(String name) {
        return new NameComponent(name);
    }

    public static NameComponent fakeRadarName() {
        String[] types = {
                "Radar", "Scanner", "Detector", "Watcher",
                "Array", "Tracker", "Sensor", "Surveyor", "Beacon"
        };
        String type = types[faker.number().numberBetween(0, types.length)];

        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase();
        } else {
            String[] radarPrefixes = {"SIGHT", "HAWK", "EAGLE", "PULSE", "OMNI", "AURA", "VECTOR", "AEGIS"};
            prefix = radarPrefixes[faker.number().numberBetween(0, radarPrefixes.length)];
        }

        // Радиус обнаружения, например: 50 km, 120 km ... 500 km
        int rangeKm = faker.number().numberBetween(5, 50) * 10;

        return new NameComponent(String.format("%s-%s [%d km]", prefix, type, rangeKm));
    }
    public static NameComponent fakeJammerName() {
        String[] types = {
                "Jammer", "Scrambler", "Suppressor", "Nullifier",
                "Disruptor", "Blocker", "Silencer", "Isolator"
        };
        String type = types[faker.number().numberBetween(0, types.length)];

        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase();
        } else {
            String[] aggressivePrefixes = {"EMP", "NULL", "VOID", "NOISE", "STATIC", "DDOS"};
            prefix = aggressivePrefixes[faker.number().numberBetween(0, aggressivePrefixes.length)];
        }

        int power = faker.number().numberBetween(10, 99) * 10;

        return new NameComponent(String.format("%s-%s [%d dBm]", prefix, type, power));
    }

    public static NameComponent fakeStructureName() {
        String abbr = faker.hacker().abbreviation().toUpperCase();
        int num = faker.number().numberBetween(10, 999);
        return new NameComponent(String.format("%s-Gateway %03d", abbr, num));
    }

    public static NameComponent fakeExtractorName() {
        String verb = faker.hacker().verb();
        String noun = faker.hacker().noun();
        return new NameComponent(capitalize(verb) + " " + capitalize(noun));
    }

    public static NameComponent fakeHealerName() {
        String[] types = {
                "Patcher", "Restorer", "Sanitizer", "Optimizer",
                "Debugger", "Rebuilder", "Recovery Unit", "Shield"
        };
        String type = types[faker.number().numberBetween(0, types.length)];

        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase();
        } else {
            String[] safePrefixes = {"SYS", "REC", "DEF", "SAFE", "CLR", "NET"};
            prefix = safePrefixes[faker.number().numberBetween(0, safePrefixes.length)];
        }

        int majorVersion = faker.number().numberBetween(1, 9);
        int minorVersion = faker.number().numberBetween(0, 99);

        return new NameComponent(String.format("%s-%s (v%d.%02d)", prefix, type, majorVersion, minorVersion));
    }


    public static NameComponent fakeTaskName() {
        String[] systems = {
                "Data Sink", "Analytics Engine", "Neural Core",
                "Archive", "Mainframe", "Cluster", "Synthesizer",
                "Processing Vault", "Training Node", "Compute Facility"
        };
        String system = systems[faker.number().numberBetween(0, systems.length)];

        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase();
        } else {
            String[] taskPrefixes = {"PROJECT", "TASK", "OP", "CYPHER", "LOGIC", "NEXUS", "DEEP", "SYNAPSE"};
            prefix = taskPrefixes[faker.number().numberBetween(0, taskPrefixes.length)];
        }

        // Идентификатор задачи или требуемый объем данных в Терабайтах/Петабайтах
        if (faker.bool().bool()) {
            int code = faker.number().numberBetween(100, 999);
            return new NameComponent(String.format("%s-%s #%d", prefix, system, code));
        } else {
            int targetDataTb = faker.number().numberBetween(1, 50) * 10;
            return new NameComponent(String.format("%s-%s [%d TB]", prefix, system, targetDataTb));
        }
    }

    public static NameComponent fakeProcessorName() {
        String star = faker.space().constellation();
        String[] suffixes = {"Mainframe", "Core", "Node", "Cluster"};
        String suffix = suffixes[faker.number().numberBetween(0, suffixes.length)];
        return new NameComponent(star + " " + suffix);
    }

    public static NameComponent fakeTransmitterName() {
        String abbr = faker.hacker().abbreviation().toUpperCase();
        String[] types = {"Relay", "Uplink", "Antenna", "Beacon", "Emitter", "Broadcast", "Tower"};
        String type = types[faker.number().numberBetween(0, types.length)];

        return new NameComponent(String.format("%s-%s", abbr, type));
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static final ComponentMapper<NameComponent> mapper = ComponentMapper.getFor(NameComponent.class);


}