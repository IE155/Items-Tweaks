package io.qzz.iie.mixin.client.appearance;

import io.qzz.iie.client.appearance.ClientSkinOverride;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces only the local player's rendered skin and cape; the server and other clients are unchanged. */
@Mixin(PlayerListEntry.class)
public abstract class ClientSkinOverrideMixin {
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void itemsTweaks$useLocalSkinOverride(CallbackInfoReturnable<SkinTextures> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null
                || !((PlayerListEntry) (Object) this).getProfile().equals(client.player.getGameProfile())) {
            return;
        }

        cir.setReturnValue(ClientSkinOverride.applyOverrides(cir.getReturnValue()));
    }
}
