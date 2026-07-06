package com.mixfa.freq_wars.api.model;

import java.util.concurrent.CompletableFuture;

public interface Game {
    void putToCloudStorage(ResourceToken ot);
    int cloudStorageInventoryId();
    CompletableFuture<BandwidthPipe> requestPipe();
    <T extends Structure> CompletableFuture<T> deployProcessor(int x, int y, StructureCreators.Processor<T> processorCreator);
    <T extends Structure> CompletableFuture<T> deployMiner(int x, int y, StructureCreators.Miner<T> minerCreator);
}
