package com.mixfa.freq_wars.api.model;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.system.BandwidthSystem;
import com.mixfa.freq_wars.internal.logic.system.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.system.MiningSystem;
import com.mixfa.freq_wars.internal.logic.system.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.system.jshell.JShellCommandsSystem;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class Game {
    private static JShellCommandsSystem jShellCommandsSystem;
    private static CloudStorageSystem cloudStorageSystem;

    public static void init(Engine engine) {
        jShellCommandsSystem = engine.getSystem(JShellCommandsSystem.class);
        cloudStorageSystem = engine.getSystem(CloudStorageSystem.class);
    }

    public static void putToCloudStorage(ResourceToken ot) {
        jShellCommandsSystem.addCommand(engine -> engine.getSystem(CloudStorageSystem.class).putToStorage(ot));
    }

    public static int cloudStorageInventoryId() {
        return cloudStorageSystem.inventoryId();
    }

    public static CompletableFuture<BandwidthPipe> requestPipe() {
        return asFuture(eng -> eng.getSystem(BandwidthSystem.class).deployPipe());
    }

    private static <T> CompletableFuture<T> asFuture(
            Function<Engine, T> function
    ) {
        var future = new CompletableFuture<T>();
        jShellCommandsSystem.addCommand(engine -> {
            try {
                future.complete(
                        function.apply(engine)
                );
            } catch (Exception ex) {
                future.completeExceptionally(ex);
            }
        });
        return future;
    }

    public static <T extends Structure> CompletableFuture<T> deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator) {
        return asFuture(eng -> eng.getSystem(ResourceProcessingSystem.class).deployResourceProcesor(x, y, processorCreator));
    }

    public static <T extends Structure> CompletableFuture<T> deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator) {
        return asFuture(eng -> eng.getSystem(MiningSystem.class).deployMiner(x, y, minerCreator));
    }
}
