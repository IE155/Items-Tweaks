package io.qzz.iie.events.portal;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public final class EndPortalFrameEvent {
    private EndPortalFrameEvent() {
    }

    public static void registerEvents() {
        UseBlockCallback.EVENT.register((PlayerEntity player, World world, Hand hand, BlockHitResult hit) -> {
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);

            if (!player.isSneaking() || !state.isOf(Blocks.END_PORTAL_FRAME)
                    || !state.get(EndPortalFrameBlock.EYE)) {
                return ActionResult.PASS;
            }

            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }

            world.setBlockState(pos, state.with(EndPortalFrameBlock.EYE, false), 3);
            world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);

            // 取下眼睛后，强制移除以该框架为中心 5x5x5 范围内的所有末地传送门方块。
            removeNearbyEndPortals(world, pos);

            ItemEntity itemEntity = new ItemEntity(
                    world,
                    pos.getX() + 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5,
                    new ItemStack(Items.ENDER_EYE)
            );
            world.spawnEntity(itemEntity);

            return ActionResult.SUCCESS;
        });
    }

    /**
     * 移除以指定方块为中心、半径为 2 的 5x5x5 范围内的末地传送门方块。
     */
    private static void removeNearbyEndPortals(World world, BlockPos center) {
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos portalPos = center.add(x, y, z);
                    if (world.getBlockState(portalPos).isOf(Blocks.END_PORTAL)) {
                        world.setBlockState(portalPos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                    }
                }
            }
        }
    }
}
