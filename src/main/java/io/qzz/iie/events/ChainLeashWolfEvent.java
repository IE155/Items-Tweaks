package io.qzz.iie.events;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/**
 * Lets chains act as leads when used on a tamed wolf.
 */
public final class ChainLeashWolfEvent {
    private static final String CHAIN_LEASH_TAG = "items_tweaks_chain_leash";

    private ChainLeashWolfEvent() {
    }

    public static void registerEvents() {
        UseEntityCallback.EVENT.register(ChainLeashWolfEvent::useChainOnWolf);
        ServerEntityEvents.ENTITY_LOAD.register(ChainLeashWolfEvent::replaceDroppedLeadWithChain);
        ServerTickEvents.END_WORLD_TICK.register(ChainLeashWolfEvent::clearDetachedChainLeashMarkers);
    }

    private static ActionResult useChainOnWolf(
            PlayerEntity player,
            World world,
            Hand hand,
            Entity entity,
            EntityHitResult hitResult
    ) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(Items.IRON_CHAIN) || !(entity instanceof WolfEntity wolf)) {
            return ActionResult.PASS;
        }

        // Consume the interaction on both sides so the wolf's normal interaction
        // does not run after this event. State changes remain server-authoritative.
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        if (!wolf.isTamed()) {
            wolf.setTarget(player);
            return ActionResult.SUCCESS;
        }

        // Do not consume another chain if the wolf is already held by this player.
        if (wolf.isLeashed() && wolf.getLeashHolder() == player) {
            return ActionResult.SUCCESS;
        }

        if (wolf.canBeLeashedTo(player)) {
            wolf.attachLeash(player, true);
            wolf.addCommandTag(CHAIN_LEASH_TAG);
            stack.decrementUnlessCreative(1, player);
        }

        return ActionResult.SUCCESS;
    }

    /**
     * Vanilla leash data does not remember which item created the leash. When it
     * drops a lead during detachment, replace that freshly-created lead with the
     * iron chain used to attach this wolf.
     */
    private static void replaceDroppedLeadWithChain(Entity entity, ServerWorld world) {
        if (!(entity instanceof ItemEntity itemEntity)
                || itemEntity.getItemAge() != 0
                || !itemEntity.getStack().isOf(Items.LEAD)) {
            return;
        }

        WolfEntity chainLeashedWolf = world.getEntitiesByClass(
                        WolfEntity.class,
                        itemEntity.getBoundingBox().expand(1.5),
                        wolf -> wolf.getCommandTags().contains(CHAIN_LEASH_TAG) && !wolf.isLeashed()
                )
                .stream()
                .findFirst()
                .orElse(null);

        if (chainLeashedWolf == null) {
            return;
        }

        itemEntity.setStack(new ItemStack(Items.IRON_CHAIN, itemEntity.getStack().getCount()));
        chainLeashedWolf.removeCommandTag(CHAIN_LEASH_TAG);
    }

    private static void clearDetachedChainLeashMarkers(ServerWorld world) {
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof WolfEntity wolf
                    && wolf.getCommandTags().contains(CHAIN_LEASH_TAG)
                    && !wolf.isLeashed()) {
                wolf.removeCommandTag(CHAIN_LEASH_TAG);
            }
        }
    }
}
