package io.qzz.iie.client.gui;

import io.qzz.iie.client.config.ClientVisualFeatures;

enum ModuleSetting {
    TOTEM_ANIMATION("Totem Animation") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isHideTotemAnimationEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setHideTotemAnimation(enabled);
        }
    },
    TOTEM_PARTICLES("Totem Pop Particles") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isHideTotemParticlesEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setHideTotemParticles(enabled);
        }
    },
    EXPLOSION_PARTICLES("Explosion Particles") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isHideExplosionParticlesEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setHideExplosionParticles(enabled);
        }
    },
    DARKNESS_EFFECT("minecraft:darkness") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isHideDarknessEffectEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setHideDarknessEffect(enabled);
        }
    },
    FIRST_PERSON_FIRE("First-Person Fire Overlay") {
        @Override
        boolean isEnabled() {
            return ClientVisualFeatures.isHideFirstPersonFireEnabled();
        }

        @Override
        void setEnabled(boolean enabled) {
            ClientVisualFeatures.setHideFirstPersonFire(enabled);
        }
    };

    private final String displayName;

    ModuleSetting(String displayName) {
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
}
