package io.qzz.iie.client.config;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/**
 * 客户端视觉功能的状态与选项。不会向服务端发送任何改动。
 */
public final class ClientVisualFeatures {
    private static boolean fullBrightEnabled;
    private static boolean noRenderEnabled;
    private static boolean hideTotemAnimation = true;
    private static boolean hideTotemParticles = true;
    private static boolean hideExplosionParticles = true;
    private static boolean hideDarknessEffect = true;
    private static boolean hideFirstPersonFire = true;

    private ClientVisualFeatures() {
    }

    public static boolean isFullBrightEnabled() {
        return fullBrightEnabled;
    }

    public static void setFullBrightEnabled(boolean enabled) {
        fullBrightEnabled = enabled;
        ClientConfig.save();
    }

    public static boolean isNoRenderEnabled() {
        return noRenderEnabled;
    }

    public static void setNoRenderEnabled(boolean enabled) {
        noRenderEnabled = enabled;
        ClientConfig.save();
    }

    public static boolean isTotemAnimationHidden() {
        return noRenderEnabled && hideTotemAnimation;
    }

    public static boolean isHideTotemAnimationEnabled() {
        return hideTotemAnimation;
    }

    public static void setHideTotemAnimation(boolean hidden) {
        hideTotemAnimation = hidden;
        ClientConfig.save();
    }

    public static boolean isTotemParticlesHidden() {
        return noRenderEnabled && hideTotemParticles;
    }

    public static boolean isHideTotemParticlesEnabled() {
        return hideTotemParticles;
    }

    public static void setHideTotemParticles(boolean hidden) {
        hideTotemParticles = hidden;
        ClientConfig.save();
    }

    public static boolean isExplosionParticlesHidden() {
        return noRenderEnabled && hideExplosionParticles;
    }

    public static boolean isHideExplosionParticlesEnabled() {
        return hideExplosionParticles;
    }

    public static void setHideExplosionParticles(boolean hidden) {
        hideExplosionParticles = hidden;
        ClientConfig.save();
    }

    public static boolean isDarknessEffectHidden() {
        return noRenderEnabled && hideDarknessEffect;
    }

    public static boolean isHideDarknessEffectEnabled() {
        return hideDarknessEffect;
    }

    public static void setHideDarknessEffect(boolean hidden) {
        hideDarknessEffect = hidden;
        ClientConfig.save();
    }

    public static boolean isFirstPersonFireHidden() {
        return noRenderEnabled && hideFirstPersonFire;
    }

    public static boolean isHideFirstPersonFireEnabled() {
        return hideFirstPersonFire;
    }

    public static void setHideFirstPersonFire(boolean hidden) {
        hideFirstPersonFire = hidden;
        ClientConfig.save();
    }

    public static boolean shouldHideParticle(ParticleEffect effect) {
        if (isTotemParticlesHidden() && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            return true;
        }

        return isExplosionParticlesHidden()
                && (effect.getType() == ParticleTypes.EXPLOSION || effect.getType() == ParticleTypes.EXPLOSION_EMITTER);
    }

}
