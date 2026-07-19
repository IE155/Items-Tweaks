package io.qzz.iie.mixin.test;

import io.qzz.iie.events.test.TestSwordEvent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppresses both loot and experience for a kill made by the Test Sword. */
@Mixin(LivingEntity.class)
public abstract class TestSwordNoDropsMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void itemsTweaks$skipDropsForTestSword(
            ServerWorld world,
            DamageSource damageSource,
            CallbackInfo ci
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.getCommandTags().contains(TestSwordEvent.NO_DROPS_TAG)) {
            return;
        }

        entity.removeCommandTag(TestSwordEvent.NO_DROPS_TAG);
        ci.cancel();
    }
}
