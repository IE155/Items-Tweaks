package io.qzz.iie.events.loot;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * Implements the gameplay effects for the three levels of Precise Harvesting.
 */
public final class PreciseHarvestingEvent {
    private PreciseHarvestingEvent() {
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register(PreciseHarvestingEvent::tryDropSpawnEggFromKill);
        PlayerBlockBreakEvents.AFTER.register(PreciseHarvestingEvent::dropSpawnerAndEgg);
    }

    private static void tryDropSpawnEggFromKill(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof MobEntity)
                || !(source.getAttacker() instanceof PlayerEntity player)
                || !player.getMainHandStack().isIn(ItemTags.SWORDS)) {
            return;
        }

        ServerWorld world = (ServerWorld) victim.getEntityWorld();
        int level = getLevel(world, player.getMainHandStack());
        if (level == 0 || world.getRandom().nextFloat() >= level * 0.10F) {
            return;
        }

        SpawnEggItem spawnEgg = SpawnEggItem.forEntity(victim.getType());
        if (spawnEgg == null) {
            return;
        }

        world.spawnEntity(new ItemEntity(
                world,
                victim.getX(),
                victim.getY() + victim.getHeight() * 0.5,
                victim.getZ(),
                new ItemStack(spawnEgg)
        ));
    }

    private static void dropSpawnerAndEgg(
            net.minecraft.world.World world,
            PlayerEntity player,
            BlockPos pos,
            net.minecraft.block.BlockState state,
            BlockEntity blockEntity
    ) {
        if (!(world instanceof ServerWorld serverWorld)
                || !state.isOf(Blocks.SPAWNER)
                || !player.getMainHandStack().isIn(ItemTags.PICKAXES)
                || getLevel(serverWorld, player.getMainHandStack()) < 2
                || !(blockEntity instanceof MobSpawnerBlockEntity spawner)) {
            return;
        }

        spawnDrop(serverWorld, pos, new ItemStack(Items.SPAWNER));

        Entity spawnerEntity = spawner.getLogic().getRenderedEntity(serverWorld, pos);
        if (spawnerEntity == null) {
            return;
        }

        SpawnEggItem spawnEgg = SpawnEggItem.forEntity(spawnerEntity.getType());
        if (spawnEgg != null) {
            spawnDrop(serverWorld, pos, new ItemStack(spawnEgg));
        }
    }

    private static int getLevel(ServerWorld world, ItemStack stack) {
        return world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.SILK_TOUCH.getValue())
                .map(enchantment -> EnchantmentHelper.getLevel(enchantment, stack))
                .orElse(0);
    }

    private static void spawnDrop(ServerWorld world, BlockPos pos, ItemStack stack) {
        world.spawnEntity(new ItemEntity(
                world,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack
        ));
    }
}
