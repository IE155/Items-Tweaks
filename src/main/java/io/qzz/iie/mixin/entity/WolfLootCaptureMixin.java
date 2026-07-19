package io.qzz.iie.mixin.entity;

import io.qzz.iie.events.entity.WolfLootCarrierEvent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/** Routes loot-table output directly into a tamed killer wolf's persistent storage. */
@Mixin(LivingEntity.class)
public abstract class WolfLootCaptureMixin {
    @Redirect(
            method = "dropLoot(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;ZLnet/minecraft/registry/RegistryKey;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;generateLoot(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;ZLnet/minecraft/registry/RegistryKey;Ljava/util/function/Consumer;)V"
            )
    )
    private void itemsTweaks$captureWolfKillLoot(
            LivingEntity victim,
            ServerWorld world,
            DamageSource source,
            boolean causedByPlayer,
            RegistryKey<LootTable> lootTable,
            Consumer<ItemStack> vanillaDropConsumer
    ) {
        Consumer<ItemStack> consumer = WolfLootCarrierEvent.createLootConsumer(source, vanillaDropConsumer);
        victim.generateLoot(world, source, causedByPlayer, lootTable, consumer);
    }
}
