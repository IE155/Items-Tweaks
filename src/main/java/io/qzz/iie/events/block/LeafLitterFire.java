package io.qzz.iie.events.block;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.WeakHashMap;

/** Ignites a large pile of loaded leaf-litter item entities without scanning player areas. */
public final class LeafLitterFire {
    private static final int CHECK_INTERVAL_TICKS = 10;
    private static final int FIRE_THRESHOLD = 128;
    private static final Map<ServerWorld, LeafLitterFireTracker> TRACKERS = new WeakHashMap<>();

    private LeafLitterFire() {
    }

    public static void registerEvents() {
        ServerEntityEvents.ENTITY_LOAD.register(LeafLitterFire::trackLeafLitterItem);
        ServerTickEvents.END_WORLD_TICK.register(LeafLitterFire::checkTrackedLeafLitter);
    }

    private static void trackLeafLitterItem(Entity entity, ServerWorld world) {
        if (entity instanceof ItemEntity itemEntity && isLeafLitter(itemEntity)) {
            TRACKERS.computeIfAbsent(world, ignored -> new LeafLitterFireTracker(FIRE_THRESHOLD))
                    .track(itemEntity.getUuid());
        }
    }

    private static void checkTrackedLeafLitter(ServerWorld world) {
        if (world.getTime() % CHECK_INTERVAL_TICKS != 0) {
            return;
        }

        LeafLitterFireTracker tracker = TRACKERS.get(world);
        if (tracker == null) {
            return;
        }

        for (long packedPosition : tracker.findNewlyTriggeredPositions(
                entityId -> snapshotOfLeafLitter(world.getEntity(entityId)))) {
            spawnFireAtPosition(world, BlockPos.fromLong(packedPosition));
        }

        if (tracker.isEmpty()) {
            TRACKERS.remove(world);
        }
    }

    private static LeafLitterFireTracker.Snapshot snapshotOfLeafLitter(Entity entity) {
        if (!(entity instanceof ItemEntity itemEntity) || !isLeafLitter(itemEntity)) {
            return null;
        }
        return new LeafLitterFireTracker.Snapshot(itemEntity.getBlockPos().asLong(), itemEntity.getStack().getCount());
    }

    private static boolean isLeafLitter(ItemEntity itemEntity) {
        return !itemEntity.isRemoved() && itemEntity.getStack().isOf(Items.LEAF_LITTER);
    }

    private static void spawnFireAtPosition(ServerWorld world, BlockPos pos) {
        if (world.getBlockState(pos).isAir()) {
            world.setBlockState(pos, Blocks.FIRE.getDefaultState());
            return;
        }

        BlockPos firePos = pos.up();
        if (world.getBlockState(firePos).isAir()) {
            world.setBlockState(firePos, Blocks.FIRE.getDefaultState());
        }
    }
}
