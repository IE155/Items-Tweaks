package io.qzz.iie.mixin.combat;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.TridentItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 允许三叉戟的激流附魔在无水环境下也能使用。
 *
 * 只改写 TridentItem 蓄力和释放时的环境检查，绝不能改写实体通用的
 * isTouchingWaterOrRain，否则会影响灭火和其他原版机制。
 */
@Mixin(TridentItem.class)
public class TridentRiptideMixin {
    @Redirect(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isTouchingWaterOrRain()Z"
            )
    )
    private boolean allowRiptideReleaseOutsideWater(PlayerEntity player) {
        return true;
    }

    @Redirect(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isTouchingWaterOrRain()Z"
            )
    )
    private boolean allowRiptideChargingOutsideWater(PlayerEntity player) {
        return true;
    }
}
