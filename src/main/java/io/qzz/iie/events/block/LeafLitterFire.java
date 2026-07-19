package io.qzz.iie.events.block;


import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class LeafLitterFire {

    // 检测频率：每10tick(0.5秒)检查一次
    private static final int CHECK_INTERVAL = 10;
    
    // 触发阈值：128个枯叶
    private static final int FIRE_THRESHOLD = 128;
    private static final int MAX_PLAYER_SCANS_PER_INTERVAL = 4;

    // WeakHashMap 不会阻止已卸载世界被垃圾回收。
    private static final Map<ServerWorld, Set<BlockPos>> TRIGGERED_POSITIONS = new WeakHashMap<>();
    private static final Map<ServerWorld, Integer> NEXT_PLAYER_INDEX = new WeakHashMap<>();

    public static void registerEvents() {
        registerLeafLitterItemEntityEvent();
    }
    
    /**
     * 定期检查枯叶物品实体堆积
     * 优化策略：
     * 1. 遍历所有枯叶物品实体，而不是扫描方块位置
     * 2. 按方块位置分组统计
     * 3. 达到阈值后生成火焰
     */
    private static void registerLeafLitterItemEntityEvent() {
        ServerTickEvents.END_WORLD_TICK.register((ServerWorld world) -> {
            if (world.isClient()) {
                return;
            }
            
            long time = world.getTime();
            if (time % CHECK_INTERVAL != 0) {
                return;
            }
            
            // 分别检查每一位玩家附近；不能只检查玩家列表中的第一位玩家。
            var players = world.getPlayers();
            if (players.isEmpty()) {
                TRIGGERED_POSITIONS.remove(world);
                NEXT_PLAYER_INDEX.remove(world);
                return;
            }

            // 大型服务器中不能在同一个 tick 扫描全部玩家；每轮最多扫描四位，
            // 并轮换起点，让查询量保持上限。
            int startIndex = Math.floorMod(NEXT_PLAYER_INDEX.getOrDefault(world, 0), players.size());
            int scanCount = Math.min(MAX_PLAYER_SCANS_PER_INTERVAL, players.size());
            NEXT_PLAYER_INDEX.put(world, (startIndex + scanCount) % players.size());

            java.util.Set<ItemEntity> allLeafLitter = new java.util.HashSet<>();
            java.util.List<Box> scannedAreas = new java.util.ArrayList<>(scanCount);
            for (int index = 0; index < scanCount; index++) {
                var player = players.get((startIndex + index) % players.size());
                Box area = Box.of(player.getEyePos(), 64, 64, 64);
                scannedAreas.add(area);
                allLeafLitter.addAll(world.getEntitiesByClass(
                        ItemEntity.class,
                        area,
                        entity -> entity.getStack().isOf(Items.LEAF_LITTER) && !entity.isRemoved()
                ));
            }
            
            // 按方块位置分组统计
            Map<BlockPos, Integer> blockCounts = new HashMap<>();
            for (ItemEntity item : allLeafLitter) {
                BlockPos blockPos = item.getBlockPos();
                blockCounts.merge(blockPos, item.getStack().getCount(), Integer::sum);
            }
            
            Set<BlockPos> triggeredPositions = TRIGGERED_POSITIONS.computeIfAbsent(world, ignored -> new HashSet<>());
            triggeredPositions.removeIf(pos -> isInAnyScannedArea(pos, scannedAreas)
                    && blockCounts.getOrDefault(pos, 0) < FIRE_THRESHOLD);

            // 检查每个方块位置的枯叶数量
            for (Map.Entry<BlockPos, Integer> entry : blockCounts.entrySet()) {
                BlockPos pos = entry.getKey();
                int count = entry.getValue();
                
                // 达到阈值，生成火焰
                if (count >= FIRE_THRESHOLD) {
                    if (triggeredPositions.add(pos)) {
                        spawnFireAtPosition(world, pos);
                    }
                }
            }
        });
    }

    private static boolean isInAnyScannedArea(BlockPos pos, java.util.List<Box> areas) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        return areas.stream().anyMatch(area -> area.contains(x, y, z));
    }
    
    /**
     * 在指定位置生成火焰
     */
    private static void spawnFireAtPosition(ServerWorld world, BlockPos pos) {
        // 优先在当前位置生成火焰
        if (world.getBlockState(pos).isAir()) {
            world.setBlockState(pos, Blocks.FIRE.getDefaultState());
            return;
        }
        
        // 如果当前位置有方块,尝试在上方生成
        BlockPos firePos = pos.up();
        if (world.getBlockState(firePos).isAir()) {
            world.setBlockState(firePos, Blocks.FIRE.getDefaultState());
        }
    }
}
