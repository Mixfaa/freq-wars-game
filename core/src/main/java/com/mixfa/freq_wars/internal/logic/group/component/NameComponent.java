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

    public static NameComponent fakeJammerName() {
        String[] types = {
                "Jammer", "Scrambler", "Suppressor", "Nullifier",
                "Disruptor", "Blocker", "Silencer", "Isolator"
        };
        String type = types[faker.number().numberBetween(0, types.length)];

        // Выбираем: либо случайная хакерская аббревиатура, либо жестко заданный префикс
        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase(); // Например: TCP, RAM, MAC
        } else {
            String[] aggressivePrefixes = {"EMP", "NULL", "VOID", "NOISE", "STATIC", "DDOS"};
            prefix = aggressivePrefixes[faker.number().numberBetween(0, aggressivePrefixes.length)];
        }

        // Генерируем "мощность" подавления сигнала для антуража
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
        // Делаем первую букву заглавной
        return new NameComponent(capitalize(verb) + " " + capitalize(noun));
    }

    public static NameComponent fakeHealerName() {

        // Термины лечения, очистки и восстановления
        String[] types = {
                "Patcher", "Restorer", "Sanitizer", "Optimizer",
                "Debugger", "Rebuilder", "Recovery Unit", "Shield"
        };
        String type = types[faker.number().numberBetween(0, types.length)];

        // Префиксы: либо стандартная аббревиатура, либо термины защиты/системы
        String prefix;
        if (faker.bool().bool()) {
            prefix = faker.hacker().abbreviation().toUpperCase(); // Например: HTTP, RAM
        } else {
            String[] safePrefixes = {"SYS", "REC", "DEF", "SAFE", "CLR", "NET"};
            prefix = safePrefixes[faker.number().numberBetween(0, safePrefixes.length)];
        }

        // Генерируем "версию прошивки" для антуража (например, v3.14)
        int majorVersion = faker.number().numberBetween(1, 9);
        int minorVersion = faker.number().numberBetween(0, 99);

        return new NameComponent(String.format("%s-%s (v%d.%02d)", prefix, type, majorVersion, minorVersion));
    }


    // Для терминалов/вычислителей (Например: "Lyra Mainframe", "Orion Core")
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