package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.ui.window.SettingsWindowManager;

public interface UIServicesContainer {
    NetworkDataEditMenuRenderer dataEditMenuRenderer();
    SettingsWindowManager settingsWindowManager();

    final class LazyImpl implements UIServicesContainer {
        public NetworkDataEditMenuRenderer dataEditMenuRenderer;
        public SettingsWindowManager settingsWindowManager;
        private final LazyConstant<NetworkDataEditMenuRenderer> networkDataEditMenuRendererLazyConstant = LazyConstant.of(() -> dataEditMenuRenderer);
        private final LazyConstant<SettingsWindowManager> settingsWindowManagerLazyConstant= LazyConstant.of(() -> settingsWindowManager);


        @Override
        public NetworkDataEditMenuRenderer dataEditMenuRenderer() {
            return networkDataEditMenuRendererLazyConstant.get();
        }

        @Override
        public SettingsWindowManager settingsWindowManager() {
            return settingsWindowManagerLazyConstant.get();
        }
    }
}
