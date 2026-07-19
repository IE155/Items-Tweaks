package io.qzz.iie.mixin.inventory;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(ItemStack.class)
public abstract class ThrowableItemStackMixin {

    @Inject(method = "getMaxCount", at = @At("HEAD"), cancellable = true)
    private void injectBucketMaxCount(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;


        if (self.isOf(Items.EGG) || self.isOf(Items.SNOWBALL) ||
                self.isOf(Items.ENDER_PEARL)) {

            cir.setReturnValue(64);
            return;

        }

    }
}
