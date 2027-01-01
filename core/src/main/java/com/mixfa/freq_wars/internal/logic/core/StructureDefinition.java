package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.wire.component.TransmitterComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.core.function.EntityDamagePredicate;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.BatteryComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent.Consumer;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent.Generator;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.List;

import static com.mixfa.freq_wars.internal.logic.industry.PowerComponent.Priority.*;

/** Built-in registry. StructureType remains the stable player API and save identity. */
public enum StructureDefinition {
    DRILL(Category.PRODUCTION, "Drill", StructureType.MINER, "drill", '\uE014',
            "Extracts resources from a deposit.",
            (map, x, y) -> map.getWorldMap()[x][y] instanceof WorldMapTile.OreDeposit ? null : "Select an ore deposit",
            (_, _) -> {}, (_, _) -> {}, new Consumer(8, INDUSTRIAL)),
    CPU(Category.PRODUCTION, "CPU", StructureType.PROCESSOR, "processor", '\uE015',
            "Converts inputs using a selected recipe.",
            (_, _, _) -> null,
            (entity, inventory) -> {
                var processor = new ResourceProcessorComponent(entity);
                processor.research = inventory.getEngine().getSystem(ResearchSystem.class);
                entity.add(processor);
            },
            (control, id) -> control.data().add(new NetworkStructData.WorkloadData("Workload", id)),
            new Consumer(12, INDUSTRIAL)),
    BIG(DRILL, "Big miner", '\uE021', "Mines a 2x2 (16 kW) or 3x3 (24 kW) area.", StructurePrice.BIG_MINER_2X2),
    SOLAR(Category.ENERGY, "Solar array", StructureType.SOLAR_ARRAY, "processor", '\uE01E',
            "Generates full power during daylight and 30% at night.", new Generator(90, true)),
    BATTERY(Category.ENERGY, "Battery bank", StructureType.BATTERY, "database", '\uE01F',
            "Stores 3,600 kJ of surplus energy for shortages."),
    FUSION(Category.ENERGY, "Fusion reactor", StructureType.FUSION_REACTOR, "evil", '\uE020',
            "Generates power day and night.", new Generator(300, false)),
    ROUTER(Category.NETWORK, "Router", StructureType.DATABASE, "router", '\uE01D',
            "Stores or routes packets between nodes."),
    RELAY(Category.NETWORK, "Relay", StructureType.TRANSMITTER, "transmitter", '\uE016',
            "Transmits packets across the network.", (entity, _) -> entity.add(new TransmitterComponent())),
    OUTPOST(Category.NETWORK, "Outpost", StructureType.OUTPOST, "regional-hub", '\uE01C',
            "Link to the core to double local specialty yield.",
            (map, x, y) -> {
                var district = District.at(x, y);
                if (district == null) return "Select a tile in a district";
                if (OutpostComponent.find(map.getEngine(), district) != null)
                    return "District already has an outpost";
                return null;
            },
            (_, _) -> {}, (_, _) -> {}, new Consumer(15, ESSENTIAL)),
    RADAR(Category.DEFENSE, "Radar", StructureType.RADAR, "radar", '\uE018',
            "Reports nearby targets using radar pulses.",
            (entity, _) -> entity.add(new RadarComponent(entity)), new Consumer(10, ESSENTIAL)),
    JAMMER(Category.DEFENSE, "Jammer", StructureType.JAMMER, "jammer", '\uE01A',
            "Attacks reported targets using noise bursts.", (entity, _) -> {
                entity.add(new DamageComponent(500, 10 * GameConstants.TILE_HEIGHT,
                        DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                        EntityDamagePredicate.JammerDamagePredicate.instance));
                entity.add(new JammerComponent());
            }, new Consumer(10, ESSENTIAL)),
    PORTABLE(Category.DEFENSE, "Portable jammer", StructureType.PORTABLE_JAMMER,
            "portable-jammer", '\uE01B', "Consumes noise capsules.",
            (entity, _) -> entity.add(new DamageComponent(500, 4 * GameConstants.TILE_HEIGHT,
                    DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                    EntityDamagePredicate.SimpleRadiusDamagePredicate.instance)), new Consumer(10, ESSENTIAL)),
    REPAIR(Category.DEFENSE, "Repair", StructureType.HEALER, "healer", '\uE019',
            "Repairs nearby structures using repair patches.",
            (entity, _) -> entity.add(new HealingComponent(10, GameConstants.TILE_HEIGHT * 10)), new Consumer(10, ESSENTIAL)),
    CORE(Category.BASE, "Core", StructureType.CLOUD_STORAGE, "evil", '\uE017',
            "Stores resources and runs the lab.", new Generator(80, false), new Consumer(15, LAB));

    private static final EnumMap<StructureType, StructureDefinition> TYPES = new EnumMap<>(StructureType.class);
    public static final List<StructureDefinition> BUILDABLE;

    static {
        for (var item : values()) {
            if (item != BIG && TYPES.put(item.structure, item) != null)
                throw new IllegalStateException("Duplicate structure " + item.structure);
        }
        if (TYPES.size() != StructureType.values().length)
            throw new IllegalStateException("Incomplete structure definitions");
        BUILDABLE = java.util.Arrays.stream(values()).filter(item -> item.price != null).toList();
    }

    public static StructureDefinition of(StructureType type) { return TYPES.get(type); }

    @RequiredArgsConstructor
    public enum Category {
        PRODUCTION("Production"), ENERGY("Energy"), NETWORK("Network"), DEFENSE("Defense"), BASE("Base");

        public final String label;
    }

    public final Category category;
    public final String label, sprite, icon, description;
    public final StructureType structure;
    public final StructurePrice price;
    public final Technology research;
    private final PowerComponent[] capabilities;
    private final PlacementRule placementRule;
    private final Assembler assembler;
    private final ControlHook controlHook;

    @FunctionalInterface
    public interface PlacementRule {
        String check(MapSystem map, int x, int y);
    }

    @FunctionalInterface
    private interface Assembler {
        void attach(Entity entity, StructureSystem inventory);
    }

    @FunctionalInterface
    private interface ControlHook {
        void attach(StructureControlImpl control, int id);
    }

    StructureDefinition(StructureDefinition base, String label, char icon, String description, StructurePrice customPrice) {
        this(base.category, label, base.structure, base.sprite, icon, description, customPrice,
                (_, _, _) -> null, (_, _) -> {}, (_, _) -> {}, base.capabilities);
    }

    StructureDefinition(Category category, String label, StructureType type, String sprite,
                        char icon, String description, PowerComponent... capabilities) {
        this(category, label, type, sprite, icon, description, null,
                (_, _, _) -> null, (_, _) -> {}, (_, _) -> {}, capabilities);
    }

    StructureDefinition(Category category, String label, StructureType type, String sprite,
                        char icon, String description, Assembler assembler, PowerComponent... capabilities) {
        this(category, label, type, sprite, icon, description, null,
                (_, _, _) -> null, assembler, (_, _) -> {}, capabilities);
    }

    StructureDefinition(Category category, String label, StructureType type, String sprite,
                        char icon, String description, PlacementRule placementRule, Assembler assembler,
                        ControlHook controlHook, PowerComponent... capabilities) {
        this(category, label, type, sprite, icon, description, null, placementRule, assembler, controlHook, capabilities);
    }

    StructureDefinition(Category category, String label, StructureType type, String sprite,
                        char icon, String description, StructurePrice customPrice, PlacementRule placementRule,
                        Assembler assembler, ControlHook controlHook, PowerComponent... capabilities) {
        this.placementRule = placementRule;
        this.assembler = assembler;
        this.controlHook = controlHook;
        this.category = category;
        this.label = label;
        this.structure = type;
        this.sprite = sprite;
        this.icon = String.valueOf(icon);
        this.capabilities = capabilities;
        this.price = customPrice != null ? customPrice : switch (type) {
            case CLOUD_STORAGE -> null;
            case DATABASE -> StructurePrice.STRUCTURE;
            default -> StructurePrice.valueOf(type.name());
        };
        research = Technology.required(type);
        if (customPrice == null) {
            for (var component : capabilities) {
                if (component instanceof Generator g) description += " Output " + g.kilowatts() + " kW.";
                if (component instanceof Consumer c) description += " Uses " + c.kilowatts() + " kW.";
            }
        }
        this.description = description;
    }

    public static int minerPowerKw(int side) {
        return switch (side) {
            case 2 -> 16;
            case 3 -> 24;
            default -> 8;
        };
    }

    public static StructurePrice bigMinerPrice(int side) {
        return side == 3 ? StructurePrice.BIG_MINER_3X3 : StructurePrice.BIG_MINER_2X2;
    }

    public int ratedGeneration() {
        for (var capability : capabilities)
            if (capability instanceof Generator generator) return generator.kilowatts();
        return 0;
    }

    public boolean powerEquipment() { return category == Category.ENERGY; }

    /** Returns an error reason if this structure cannot be placed at (x, y), or {@code null} when valid. */
    public String placementError(MapSystem map, int x, int y) {
        if (!map.canDeployOnTile(x, y)) return "Select a free tile";
        return placementRule.check(map, x, y);
    }

    /** Returns an error reason if placement or core stock blocks construction at (x, y), or {@code null} when ready. */
    public String buildError(MapSystem map, CloudStorageSystem storage, int x, int y) {
        String error = placementError(map, x, y);
        if (error != null) return error;
        return price == null || storage.hasEnoughResources(price) ? null : "Insufficient core stock";
    }

    /** Stateful components are created once. Loading a save restores their existing state instead. */
    void assembleNew(Entity entity, StructureSystem inventory) {
        var supplies = ResourceConsumerComponent.operatingInputs.get(structure);
        if (supplies != null) entity.add(ResourceConsumerComponent.withDefault2SecTimer(entity, supplies, inventory));
        assembler.attach(entity, inventory);
    }

    void attachControlData(StructureControlImpl control, int id) {
        controlHook.attach(control, id);
    }

    public void attachCapabilities(Entity entity) {
        if (this == DRILL) {
            var pos = PositionComponent.mapper.get(entity);
            int side = pos == null ? 1 : Math.max(1, Math.round(pos.width / GameConstants.TILE_WIDTH));
            entity.add(new Consumer(minerPowerKw(side), INDUSTRIAL));
            return;
        }
        for (var capability : capabilities) entity.add(capability);
        if (this == BATTERY && entity.getComponent(BatteryComponent.class) == null)
            entity.add(new BatteryComponent());
    }
}
