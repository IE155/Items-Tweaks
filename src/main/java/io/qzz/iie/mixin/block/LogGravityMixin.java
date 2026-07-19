package io.qzz.iie.mixin.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes all blocks in the vanilla/modded {@code logs} tag fall like sand. */
@Mixin(AbstractBlock.class)
public class LogGravityMixin {
    @Inject(method = "onBlockAdded", at = @At("HEAD"))
    private void onLogBlockAdded(
            BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify, CallbackInfo ci
    ) {
        if (isLogBlock(state) && world instanceof ServerWorld serverWorld) {
            scheduleFallTick(serverWorld, pos, state);
        }
    }

    @Inject(method = "getStateForNeighborUpdate", at = @At("HEAD"))
    private void onLogNeighborUpdate(
            BlockState state, WorldView world, ScheduledTickView tickView, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighborState, Random random,
            CallbackInfoReturnable<BlockState> cir
    ) {
        if (isLogBlock(state) && direction == Direction.DOWN && world instanceof ServerWorld serverWorld) {
            scheduleFallTick(serverWorld, pos, state);
        }
    }

    @Inject(method = "scheduledTick", at = @At("HEAD"))
    private void onLogScheduledTick(
            BlockState state, ServerWorld world, BlockPos pos, Random random, CallbackInfo ci
    ) {
        if (!isLogBlock(state)) {
            return;
        }

        BlockState belowState = world.getBlockState(pos.down());
        if (belowState.isAir() || belowState.isOf(Blocks.WATER) || belowState.isOf(Blocks.LAVA)) {
            FallingBlockEntity.spawnFromBlock(world, pos, state);
        }
    }

    private void scheduleFallTick(ServerWorld world, BlockPos pos, BlockState state) {
        // Delaying by one tick coalesces the same batch of neighbour updates.
        world.scheduleBlockTick(pos, state.getBlock(), 1);
    }

    private boolean isLogBlock(BlockState state) {
        return state.isIn(BlockTags.LOGS);
    }
}
