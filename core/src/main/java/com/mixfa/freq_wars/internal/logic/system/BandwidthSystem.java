package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.api.model.BandwidthPipe;
import com.mixfa.freq_wars.api.model.BandwidthPipeLevel;
import com.mixfa.freq_wars.api.model.PipeTransferResult;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.component.BandwidthComponent;
import com.mixfa.freq_wars.internal.logic.model.BandwidthPipeImpl;
import com.mixfa.freq_wars.internal.logic.model.ResourceTokenHandle;
import com.mixfa.freq_wars.internal.logic.model.TransferRequest;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class BandwidthSystem extends IteratingSystem {
    public BandwidthSystem() {
        super(
                Family.all(BandwidthComponent.class).get(),
                5
        );
    }

    public BandwidthPipe deployPipe() {
        var engine = getEngine();
        var entity = engine.createEntity();
        entity.add(new BandwidthComponent(BandwidthPipeLevel.LEVEL_1));
        engine.addEntity(entity);
        return new BandwidthPipeImpl(this, entity);
    }

    public void enqueueTransfer(ResourceToken resourceToken, int targetInventory, Consumer<PipeTransferResult> onFinish, Entity entity) {
        var bandwidthComponent = BandwidthComponent.mapper.get(entity);
        bandwidthComponent.queue.add(new TransferRequest(resourceToken, targetInventory, onFinish));
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var bandwidthComponent = BandwidthComponent.mapper.get(entity);

        bandwidthComponent.timer += deltaTime;
        if (bandwidthComponent.timer < 1.0f) return;

        bandwidthComponent.timer = 0;

        var transferedAmount = 0.f;
        while (!bandwidthComponent.queue.isEmpty() && (transferedAmount < bandwidthComponent.level.bandwidth)) {
            var transferRequest = bandwidthComponent.queue.poll();

            if (transferRequest.targetInventory() == transferRequest.token().inventoryId()) continue;

            var token = transferRequest.token();
            if (token instanceof ResourceTokenHandle oreTokenHandle) {

                var tokenToTransfer = oreTokenHandle;
                if (token.amount() > bandwidthComponent.level.bandwidth) {
                    tokenToTransfer = (ResourceTokenHandle) token.take(bandwidthComponent.level.bandwidth);
                }

                tokenToTransfer.getOreToken().inventoryId(transferRequest.targetInventory());
                transferedAmount += tokenToTransfer.amount();

                transferRequest.onFinish().accept(new PipeTransferResult(
                        tokenToTransfer, tokenToTransfer == oreTokenHandle ? null : oreTokenHandle
                ));
            }
        }
    }
}
