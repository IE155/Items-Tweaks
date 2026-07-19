package io.qzz.iie.mixin.client.visual;

import io.qzz.iie.client.config.ClientVisualFeatures;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InGameOverlayRenderer.class)
public class NoRenderFireOverlayMixin {
    @Redirect(
            method = "renderOverlays",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;isOnFire()Z"
            )
    )
    private boolean itemsTweaks$hideFirstPersonFire(ClientPlayerEntity player) {
        return !ClientVisualFeatures.isFirstPersonFireHidden() && player.isOnFire();
    }
}
