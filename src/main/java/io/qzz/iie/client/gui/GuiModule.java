package io.qzz.iie.client.gui;

import io.qzz.iie.client.config.ClientVisualFeatures;
import io.qzz.iie.client.render.FireballLandingRenderer;

enum GuiModule {
    BLAZE_FIREBALL("Blaze Fireball Preview") {
        @Override
        boolean isEnabled() {
            return FireballLandingRenderer.isSmallFireballPreviewEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            FireballLandingRenderer.setSmallFireballPreviewEnabled(enabled);
        }
    },
    GHAST_FIREBALL("Ghast Fireball Preview") {
        @Override
        boolean isEnabled() {
            return FireballLandingRenderer.isGhastFireballPreviewEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            FireballLandingRenderer.setGhastFireballPreviewEnabled(enabled);
        }
    },
    FULL_BRIGHT("Full Bright") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isFullBrightEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setFullBrightEnabled(enabled);
        }
    },
    NO_RENDER("No Render") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isNoRenderEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setNoRenderEnabled(enabled);
        }

        @Override
        ModuleSetting[] settings() {
            return ModuleSetting.values();
        }
    };

    private final String displayName;

    GuiModule(String displayName) {
        this.displayName = displayName;
    }

    String displayName() {
        return displayName;
    }

    abstract boolean isEnabled();

    abstract void setEnabled(boolean enabled);

    void toggle() {
        setEnabled(!isEnabled());
    }

    ModuleSetting[] settings() {
        return new ModuleSetting[0];
    }
}
