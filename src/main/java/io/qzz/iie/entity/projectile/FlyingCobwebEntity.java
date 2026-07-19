package io.qzz.iie.entity.projectile;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 飞行中的蜘蛛网实体
 * 当碰到方块或实体时会放置蜘蛛网
 */
public class FlyingCobwebEntity extends ThrownItemEntity {
    
    private final World cobwebWorld;
    
    public FlyingCobwebEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
        this.cobwebWorld = world;
    }
    
    public FlyingCobwebEntity(LivingEntity owner, World world) {
        super(EntityType.SNOWBALL, world);
        setOwner(owner);
        this.cobwebWorld = world;
    }
    
    @Override
    protected Item getDefaultItem() {
        return Items.COBWEB;
    }
    
    /**
     * 当击中实体时
     */
    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        
        if (cobwebWorld instanceof ServerWorld) {
            placeCobweb(entityHitResult.getPos().getX(), entityHitResult.getPos().getY(), entityHitResult.getPos().getZ());
            discard();
        }
    }
    
    /**
     * 当击中方块时
     */
    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);
        
        if (cobwebWorld instanceof ServerWorld) {
            BlockPos hitPos = blockHitResult.getBlockPos();
            BlockState hitState = cobwebWorld.getBlockState(hitPos);

            // 草丛、花、藤蔓等不完整方块本身就是命中位置，应该直接被蜘蛛网替换。
            // 对完整方块则仍然放置在命中面的另一侧，保持原有行为。
            BlockPos placePos = shouldPlaceCobwebOnBlock(hitState)
                    ? hitPos
                    : hitPos.offset(blockHitResult.getSide());

            placeCobweb(placePos);
            discard();
        }
    }
    
    /**
     * 在指定位置放置蜘蛛网
     */
    private void placeCobweb(double x, double y, double z) {
        BlockPos pos = new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
        placeCobweb(pos);
    }

    /**
     * 在目标位置放置蜘蛛网。空气或可被蜘蛛网替换的不完整方块都允许放置。
     */
    private void placeCobweb(BlockPos pos) {
        BlockState state = cobwebWorld.getBlockState(pos);

        if (state.isAir() || shouldPlaceCobwebOnBlock(state)) {
            cobwebWorld.setBlockState(pos, Blocks.COBWEB.getDefaultState());
        }
    }
    
    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        
        if (cobwebWorld instanceof ServerWorld) {
            discard();
        }
    }
    
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
    }
    
    /**
     * 每帧检测是否碰到特殊方块（如草丛等高草类方块）
     * 这些方块不会触发正常的碰撞检测
     */
    @Override
    public void tick() {
        super.tick();
        
        // 只在服务端执行
        if (!(cobwebWorld instanceof ServerWorld)) {
            return;
        }
        
        // 如果实体已经标记为移除，则不再检测
        if (this.isRemoved()) {
            return;
        }
        
        // 获取当前所在位置的方块
        BlockPos currentPos = this.getBlockPos();
        BlockState blockState = cobwebWorld.getBlockState(currentPos);
        
        // 检测是否碰到可放置蜘蛛网的非空气方块（如草丛、高草等）
        if (shouldPlaceCobwebOnBlock(blockState)) {
            placeCobweb(this.getX(), this.getY(), this.getZ());
            discard();
        }
    }
    
    /**
     * 无碰撞体的方块（草、花、藤蔓及模组方块等）会被直接替换。
     * 有碰撞体的完整方块仍按命中面放置，避免错误替换泥土等实体方块。
     */
    private boolean shouldPlaceCobwebOnBlock(BlockState state) {
        return !state.isAir()
                && (state.isOf(Blocks.COBWEB)
                || state.getCollisionShape(cobwebWorld, BlockPos.ORIGIN).isEmpty());
    }
}
