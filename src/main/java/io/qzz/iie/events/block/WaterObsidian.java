package io.qzz.iie.events.block;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WaterObsidian {

    public static void registerEvents() {
        registerObsidianConversionEvent();
        registerCryingObsidianConversionEvent();
    }

    /**
     * 水瓶右键黑曜石转换为哭泣的黑曜石
     */
    private static void registerObsidianConversionEvent() {
        UseBlockCallback.EVENT.register((PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) -> {
            // 检查是否是方块点击
            if (hitResult.getType() != HitResult.Type.BLOCK) {
                return ActionResult.PASS;
            }

            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            BlockPos pos = blockHitResult.getBlockPos();
            net.minecraft.block.BlockState state = world.getBlockState(pos);

            // 检查目标方块是否为黑曜石
            if (state.getBlock() != Blocks.OBSIDIAN) {
                return ActionResult.PASS;
            }

            // 只能使用原版水瓶；空瓶和其他药水不能免费转换方块或被销毁。
            ItemStack handStack = player.getStackInHand(hand);
            if (!handStack.isOf(Items.POTION)) {
                return ActionResult.PASS;
            }

            PotionContentsComponent potionContents = handStack.get(DataComponentTypes.POTION_CONTENTS);
            if (potionContents == null || !potionContents.matches(Potions.WATER)) {
                return ActionResult.PASS;
            }

            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }

            // 将黑曜石变为哭泣的黑曜石
            world.setBlockState(pos, Blocks.CRYING_OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

            // 非创造模式才消耗物品
            if (!player.isCreative()) {
                // 减少水瓶
                handStack.decrement(1);

                // 尝试给玩家玻璃瓶
                if (!player.getInventory().insertStack(new ItemStack(Items.GLASS_BOTTLE))) {
                    // 如果背包满了，掉落玻璃瓶
                    ItemEntity itemEntity = new ItemEntity(
                            world,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            new ItemStack(Items.GLASS_BOTTLE)
                    );
                    world.spawnEntity(itemEntity);
                }
            }

            return ActionResult.SUCCESS;
        });
    }

    /**
     * 玻璃瓶右键哭泣的黑曜石转换为普通黑曜石
     */
    private static void registerCryingObsidianConversionEvent() {
        UseBlockCallback.EVENT.register((PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) -> {
            // 检查是否是方块点击
            if (hitResult.getType() != HitResult.Type.BLOCK) {
                return ActionResult.PASS;
            }

            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            BlockPos pos = blockHitResult.getBlockPos();
            net.minecraft.block.BlockState state = world.getBlockState(pos);

            // 检查目标方块是否为哭泣的黑曜石
            if (state.getBlock() != Blocks.CRYING_OBSIDIAN) {
                return ActionResult.PASS;
            }

            // 检查玩家手持物品是否为玻璃瓶
            ItemStack handStack = player.getStackInHand(hand);
            if (!handStack.isOf(Items.GLASS_BOTTLE)) {
                return ActionResult.PASS;
            }

            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }

            // 将哭泣的黑曜石变为普通黑曜石
            world.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

            // 非创造模式才消耗物品
            if (!player.isCreative()) {
                // 减少玻璃瓶
                handStack.decrement(1);

                // 尝试给玩家水瓶
                ItemStack waterBottleStack = new ItemStack(Items.POTION);
                waterBottleStack.set(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(Potions.WATER));

                if (!player.getInventory().insertStack(waterBottleStack)) {
                    // 如果背包满了，掉落水瓶
                    ItemEntity itemEntity = new ItemEntity(
                            world,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            waterBottleStack
                    );
                    world.spawnEntity(itemEntity);
                }
            }

            return ActionResult.SUCCESS;
        });
    }
}
