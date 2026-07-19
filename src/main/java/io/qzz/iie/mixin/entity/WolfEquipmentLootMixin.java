package io.qzz.iie.mixin.entity;

import io.qzz.iie.events.entity.WolfLootCarrierEvent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds eligible equipment drops to a tamed killer wolf's carried loot. */
@Mixin(MobEntity.class)
public abstract class WolfEquipmentLootMixin {
    @Unique
    private DamageSource itemsTweaks$equipmentDropSource;

    @Inject(method = "dropEquipment", at = @At("HEAD"))
    private void itemsTweaks$rememberEquipmentDropSource(
            ServerWorld world, DamageSource source, boolean causedByPlayer, CallbackInfo ci
    ) {
        itemsTweaks$equipmentDropSource = source;
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void itemsTweaks$clearEquipmentDropSource(
            ServerWorld world, DamageSource source, boolean causedByPlayer, CallbackInfo ci
    ) {
        itemsTweaks$equipmentDropSource = null;
    }

    @Redirect(
            method = "dropEquipment",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/mob/MobEntity;dropStack(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/item/ItemStack;)Lnet/minecraft/entity/ItemEntity;"
            )
    )
    private ItemEntity itemsTweaks$captureEquipmentDrop(MobEntity victim, ServerWorld world, ItemStack stack) {
        if (itemsTweaks$equipmentDropSource != null
                && WolfLootCarrierEvent.tryCarryLoot(itemsTweaks$equipmentDropSource, stack)) {
            return null;
        }
        return victim.dropStack(world, stack);
    }
}
