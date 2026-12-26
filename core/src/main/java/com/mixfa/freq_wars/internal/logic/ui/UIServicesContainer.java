package com.mixfa.freq_wars.internal.logic.ui;

public interface UIServicesContainer {
    NetworkDataEditMenuRenderer dataEditMenuRenderer();

    final class LazyImpl implements UIServicesContainer {
        public NetworkDataEditMenuRenderer dataEditMenuRenderer;
        private final LazyConstant<NetworkDataEditMenuRenderer> networkDataEditMenuRendererLazyConstant = LazyConstant.of(() -> dataEditMenuRenderer);


        @Override
        public NetworkDataEditMenuRenderer dataEditMenuRenderer() {
            return networkDataEditMenuRendererLazyConstant.get();
        }
    }
}
