package io.qzz.iie.mixin.client.visual;

import io.qzz.iie.client.config.ClientVisualFeatures;
import com.mojang.blaze3d.buffers.Std140Builder;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.21.11 的世界亮度由 Lightmap Shader 生成；仅修改 Gamma 不会照亮零光照区域。
 */
@Mixin(LightmapTextureManager.class)
public class FullBrightLightmapMixin {
    private static final String PUT_FLOAT = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;";

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = PUT_FLOAT, ordinal = 3), index = 0)
    private float itemsTweaks$forceNightVisionLightmap(float value) {
        return ClientVisualFeatures.isFullBrightEnabled() ? 1.0F : value;
    }

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = PUT_FLOAT, ordinal = 4), index = 0)
    private float itemsTweaks$removeDarknessScale(float value) {
        return ClientVisualFeatures.isFullBrightEnabled() ? 0.0F : value;
    }

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = PUT_FLOAT, ordinal = 5), index = 0)
    private float itemsTweaks$removeWorldDarkening(float value) {
        return ClientVisualFeatures.isFullBrightEnabled() ? 0.0F : value;
    }

    /** 只隐藏状态效果 minecraft:darkness，不影响原版的其他画面暗化。 */
    @Redirect(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F"
            )
    )
    private float itemsTweaks$hideDarknessStatusEffect(
            ClientPlayerEntity player,
            RegistryEntry<StatusEffect> effect,
            float tickProgress
    ) {
        if (ClientVisualFeatures.isDarknessEffectHidden() && effect.equals(StatusEffects.DARKNESS)) {
            return 0.0F;
        }
        return player.getEffectFadeFactor(effect, tickProgress);
    }
}
