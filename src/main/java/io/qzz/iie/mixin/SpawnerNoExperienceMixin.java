package io.qzz.iie.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevents the vanilla spawner XP drop for Precise Harvesting II and III. */
@Mixin(SpawnerBlock.class)
public abstract class SpawnerNoExperienceMixin {
    @Inject(method = "onStacksDropped", at = @At("HEAD"), cancellable = true)
    private void itemsTweaks$skipExperienceForHighLevelPreciseHarvesting(
            BlockState state,
            ServerWorld world,
            BlockPos pos,
            ItemStack tool,
            boolean dropExperience,
            CallbackInfo ci
    ) {
        int silkTouchLevel = world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.SILK_TOUCH.getValue())
                .map(enchantment -> EnchantmentHelper.getLevel(enchantment, tool))
                .orElse(0);

        if (silkTouchLevel >= 2) {
            ci.cancel();
        }
    }
}
