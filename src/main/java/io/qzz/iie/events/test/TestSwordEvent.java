package io.qzz.iie.events.test;

import io.qzz.iie.ItemsTweaks;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Gameplay effects for the Test Sword. */
public final class TestSwordEvent {
    public static final String NO_DROPS_TAG = "items_tweaks_test_sword_no_drops";
    private static int horizontalRadius = 16;
    private static int verticalRadius = 16;

    private TestSwordEvent() {
    }

    public static void registerEvents() {
        AttackEntityCallback.EVENT.register(TestSwordEvent::instantlyKillTarget);
        UseEntityCallback.EVENT.register(TestSwordEvent::clearNearbyMatchingEntities);
    }

    public static void setClearScope(int horizontal, int vertical) {
        horizontalRadius = horizontal;
        verticalRadius = vertical;
    }

    public static int getHorizontalRadius() {
        return horizontalRadius;
    }

    public static int getVerticalRadius() {
        return verticalRadius;
    }

    private static ActionResult instantlyKillTarget(
            PlayerEntity player,
            World world,
            Hand hand,
            Entity target,
            EntityHitResult hitResult
    ) {
        if (!player.getStackInHand(hand).isOf(ItemsTweaks.TEST_SWORD) || !(target instanceof LivingEntity livingEntity)) {
            return ActionResult.PASS;
        }

        if (world instanceof ServerWorld serverWorld) {
            livingEntity.addCommandTag(NO_DROPS_TAG);
            boolean damaged = livingEntity.damage(
                    serverWorld,
                    player.getDamageSources().playerAttack(player),
                    Float.MAX_VALUE
            );
            // Do not leave the marker behind if a damage immunity or a totem
            // prevents the target from dying.
            if (!damaged || livingEntity.isAlive()) {
                livingEntity.removeCommandTag(NO_DROPS_TAG);
            }
        }

        // Consume the normal attack: the sword's -1 attack damage never affects this effect.
        return ActionResult.SUCCESS;
    }

    private static ActionResult clearNearbyMatchingEntities(
            PlayerEntity player,
            World world,
            Hand hand,
            Entity target,
            EntityHitResult hitResult
    ) {
        if (!player.getStackInHand(hand).isOf(ItemsTweaks.TEST_SWORD)) {
            return ActionResult.PASS;
        }

        if (world instanceof ServerWorld serverWorld) {
            Box range = target.getBoundingBox().expand(horizontalRadius, verticalRadius, horizontalRadius);
            serverWorld.getEntitiesByType(target.getType(), range, entity -> true).forEach(Entity::discard);
        }

        return ActionResult.SUCCESS;
    }
}
