package io.qzz.iie.events;

import io.qzz.iie.network.ThrowTntPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 服务端验证并执行 TNT 投掷。 */
public final class TntThrowEvent {
    private static final double SNOWBALL_THROW_SPEED = 1.5D;

    private TntThrowEvent() {
    }

    public static void registerEvents() {
        PayloadTypeRegistry.playC2S().register(ThrowTntPayload.ID, ThrowTntPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ThrowTntPayload.ID, (payload, context) -> throwTnt(context.player()));
    }

    private static void throwTnt(PlayerEntity player) {
        ItemStack stack = player.getMainHandStack();
        if (!stack.isOf(Items.TNT) || player.isSpectator()) {
            return;
        }

        World world = player.getEntityWorld();
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        Vec3d launchPosition = player.getEyePos().add(direction.multiply(0.5D));
        TntEntity tnt = new TntEntity(
                world,
                launchPosition.x,
                launchPosition.y,
                launchPosition.z,
                player
        );
        // TNT 每 tick 受重力影响，因此该初速度会产生与雪球相同风格的抛物线。
        tnt.setVelocity(direction.multiply(SNOWBALL_THROW_SPEED));
        world.spawnEntity(tnt);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.PLAYERS, 1.0F, 1.0F);

        if (!player.isCreative()) {
            stack.decrement(1);
        }
    }
}
