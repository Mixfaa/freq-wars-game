package com.mixfa.freq_wars.internal.logic.serialization.serializer;

import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.Registration;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultClassResolver;
import com.esotericsoftware.kryo.util.IdentityObjectIntMap;
import com.esotericsoftware.kryo.util.IntMap;
import com.esotericsoftware.kryo.util.ObjectMap;

import java.util.Map;


public class JShellNameClassResolver extends DefaultClassResolver {

    private static final String PREFIX = "JSHELL.";
    private static final String BUILTIN = "com.mixfa.freq_wars.api.impls.DefaultImpl$";
    private static final String ROUTING = "com.mixfa.freq_wars.api.impls.routing.";
    // Old saves store the exact nested class name and field layout.
    private static final Map<String, String> renamed = Map.ofEntries(
            Map.entry(BUILTIN + "CircularRouterImpl", ROUTING + "SimpleRouters$RoundRobinRouter"),
            Map.entry(BUILTIN + "RoundRobinRouter", ROUTING + "SimpleRouters$RoundRobinRouter"),
            Map.entry(BUILTIN + "EvenPartsRouter", ROUTING + "SimpleRouters$EqualSplitRouter"),
            Map.entry(BUILTIN + "EqualSplitRouter", ROUTING + "SimpleRouters$EqualSplitRouter"),
            Map.entry(BUILTIN + "ShareRouter", ROUTING + "SimpleRouters$ShareRouter"),
            Map.entry(BUILTIN + "CloudStorageRouter", ROUTING + "SimpleRouters$CloudStorageRouter"),
            Map.entry(BUILTIN + "OnDemandRouter", ROUTING + "DemandRouters$OnDemandRouter"),
            Map.entry(BUILTIN + "SupplyRouter", ROUTING + "DemandRouters$SupplyRouter"),
            Map.entry(BUILTIN + "MultiHopDemandRouter", ROUTING + "DemandRouters$MultiHopDemandRouter"),
            Map.entry(BUILTIN + "UseRouter", ROUTING + "UseRouter"),
            Map.entry(BUILTIN + "NopStructrue", ROUTING + "CombatBehaviors$LocalStorage"),
            Map.entry(BUILTIN + "NopRouter", ROUTING + "CombatBehaviors$LocalStorage"),
            Map.entry(BUILTIN + "LocalStorage", ROUTING + "CombatBehaviors$LocalStorage"),
            Map.entry(BUILTIN + "Service", ROUTING + "CombatBehaviors$Service"),
            Map.entry(BUILTIN + "RadarBroadcaster", ROUTING + "CombatBehaviors$RadarBroadcaster"),
            Map.entry(BUILTIN + "SimpleJammer", ROUTING + "CombatBehaviors$NearestTargetJammer"),
            Map.entry(BUILTIN + "NearestTargetJammer", ROUTING + "CombatBehaviors$NearestTargetJammer")
    );

    private final ClassLoader jshellClassLoader;
    private final Map<String, Class<?>> nameToJShellClass;

    public JShellNameClassResolver(ClassLoader jshellClassLoader, Map<String, Class<?>> nameToClass) {
        this.jshellClassLoader = jshellClassLoader;
        this.nameToJShellClass = nameToClass;
    }

    private boolean isJShellClass(Class<?> type) {
        return type.getClassLoader() == jshellClassLoader;
    }

    private String simpleName(Class<?> type) {
        String n = type.getName();
        int idx = Math.max(n.lastIndexOf('.'), n.lastIndexOf('$'));
        return n.substring(idx + 1);
    }

    @Override
    protected void writeName(Output output, Class type, Registration registration) {
        String nameToWrite = isJShellClass(type) ? (PREFIX + simpleName(type)) : type.getName();

        output.writeVarInt(NAME + 2, true);
        if (classToNameId != null) {
            int cachedId = classToNameId.get(type, -1);
            if (cachedId != -1) {
                output.writeVarInt(cachedId, true);
                return;
            }
        }
        int nameId = nextNameId++;
        if (classToNameId == null) classToNameId = new IdentityObjectIntMap<>();
        classToNameId.put(type, nameId);
        output.writeVarInt(nameId, true);
        output.writeString(nameToWrite);
    }

    @Override
    protected Registration readName(Input input) {
        int nameId = input.readVarInt(true);
        if (nameIdToClass == null) nameIdToClass = new IntMap<>();
        Class type = nameIdToClass.get(nameId);
        if (type == null) {
            String name = input.readString();
            name = renamed.getOrDefault(name, name);

            if (name.startsWith(PREFIX)) {
                String simple = name.substring(PREFIX.length());
                type = nameToJShellClass.get(simple);
                if (type == null) {
                    throw new KryoException("Нет загруженного JShell-класса '" + simple +
                            "'. Проверь, что setJShellClasses(...) вызван с актуальной картой.");
                }
            } else {
                type = getTypeByName(name);
                if (type == null) {
                    try {
                        type = Class.forName(name, false, kryo.getClassLoader());
                    } catch (ClassNotFoundException ex) {
                        throw new KryoException("Unable to find class: " + name, ex);
                    }
                    if (nameToClass == null) nameToClass = new ObjectMap<>();
                    nameToClass.put(name, type);
                }
            }
            nameIdToClass.put(nameId, type);
        }
        return kryo.getRegistration(type);
    }
}