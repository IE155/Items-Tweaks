package io.qzz.iie.events.combat;

import io.qzz.iie.newitems.NaSwordItem;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/** Extends the Na Sword reaction to non-living entities, which Item#postHit cannot observe. */
public final class NaSwordHitEvent {
    private NaSwordHitEvent() {
    }

    public static void registerEvents() {
        AttackEntityCallback.EVENT.register(NaSwordHitEvent::reactToNonLivingTargets);
    }

    private static ActionResult reactToNonLivingTargets(
            PlayerEntity player,
            World world,
            Hand hand,
            Entity target,
            EntityHitResult hitResult
    ) {
        if (target instanceof LivingEntity
                || !(player.getStackInHand(hand).getItem() instanceof NaSwordItem)
                || !(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        NaSwordItem.handleEntityHit(serverWorld, target, player);
        return ActionResult.PASS;
    }
}
