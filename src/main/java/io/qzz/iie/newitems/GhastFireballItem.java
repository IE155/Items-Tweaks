package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 右键发射原版恶魂火球的服务器同步物品。 */
public class GhastFireballItem extends Item {
    public static final RegistryKey<Item> GHAST_FIREBALL_KEY = RegistryKey.of(
            RegistryKeys.ITEM, Identifier.of(ItemsTweaks.MOD_ID, "ghast_fireball")
    );

    private static final int EXPLOSION_POWER = 1;
    private static final float PROJECTILE_SPEED = 0.6F;
    private static final double JUMP_VELOCITY = 0.75D;
    private static final int USE_COOLDOWN_TICKS = 6;

    public GhastFireballItem() {
        super(new Item.Settings().registryKey(GHAST_FIREBALL_KEY).maxCount(64));
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (player.getItemCooldownManager().isCoolingDown(stack)) {
            return ActionResult.FAIL;
        }

        if (!world.isClient()) {
            Vec3d direction = player.getRotationVec(1.0F).normalize();
            FireballEntity fireball = new FireballEntity(world, player, direction, EXPLOSION_POWER);
            fireball.setPosition(
                    player.getX() + direction.x * 1.5D,
                    player.getEyeY() + direction.y * 1.5D,
                    player.getZ() + direction.z * 1.5D
            );
            fireball.setVelocity(direction.multiply(PROJECTILE_SPEED));
            world.spawnEntity(fireball);
            world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F);

            // 仅在地面使用时提供一次高跳，避免在空中连续使用变成飞行。
            if (player.isOnGround()) {
                player.addVelocity(0.0D, JUMP_VELOCITY, 0.0D);
            }

            if (!player.isCreative()) {
                stack.decrement(1);
            }
            player.getItemCooldownManager().set(stack, USE_COOLDOWN_TICKS);
        }

        return ActionResult.SUCCESS;
    }
}
