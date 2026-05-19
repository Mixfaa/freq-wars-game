package com.mixfa.freq_wars.api.model;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.internal.logic.system.BandwidthSystem;
import com.mixfa.freq_wars.internal.logic.system.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.system.MiningSystem;
import com.mixfa.freq_wars.internal.logic.system.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.system.jshell.JShellCommandsSystem;

import java.util.concurrent.CompletableFuture;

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
        var future = new CompletableFuture<BandwidthPipe>();
        jShellCommandsSystem.addCommand(engine -> {
            try {
                future.complete(engine.getSystem(BandwidthSystem.class).deployPipe());
            } catch (Exception ex) {
                future.completeExceptionally(ex);
            }
        });

        return future;
    }

    public static void deployProcessor(int x, int y, ProcessorCreator processorCreator) {
        jShellCommandsSystem.addCommand(engine -> engine.getSystem(ResourceProcessingSystem.class).deployResourceProcesor(x, y, processorCreator));

    }

    public static void deployMiner(int x, int y, MinerCreator minerCreator) {
        jShellCommandsSystem.addCommand(engine -> engine.getSystem(MiningSystem.class).deployMiner(x, y, minerCreator));
    }
}
