package io.qzz.iie.events;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Tamed wolves collect the drops from their own kills and bring them to their owner.
 */
public final class WolfLootCarrierEvent {
    private static final double OWNER_DELIVERY_RANGE_SQUARED = 8.0 * 8.0;
    private static final Map<UUID, List<ItemStack>> CARRIED_LOOT = new HashMap<>();

    private WolfLootCarrierEvent() {
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register(WolfLootCarrierEvent::onEntityDeath);
        ServerTickEvents.END_WORLD_TICK.register(WolfLootCarrierEvent::deliverLootToNearbyOwners);
    }

    private static void onEntityDeath(LivingEntity victim, DamageSource source) {
        if (victim instanceof WolfEntity wolf) {
            dropCarriedLootOnWolfDeath(wolf);
            return;
        }

        if (!(victim instanceof MobEntity) || !(source.getAttacker() instanceof WolfEntity wolf) || !wolf.isTamed()) {
            return;
        }

        ServerWorld world = (ServerWorld) victim.getEntityWorld();
        List<ItemEntity> drops = world.getEntitiesByClass(
                ItemEntity.class,
                victim.getBoundingBox().expand(1.5),
                itemEntity -> itemEntity.getItemAge() == 0
        );

        for (ItemEntity drop : drops) {
            carryLoot(wolf, drop.getStack());
            drop.discard();
        }
    }

    private static void carryLoot(WolfEntity wolf, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        CARRIED_LOOT.computeIfAbsent(wolf.getUuid(), ignored -> new ArrayList<>()).add(stack.copy());
    }

    private static void deliverLootToNearbyOwners(ServerWorld world) {
        // Deliver one stack every half second. This makes the wolf visibly throw
        // its carried loot instead of instantly placing a large haul in inventory.
        if (world.getTime() % 10 != 0) {
            return;
        }

        for (Entity entity : world.iterateEntities()) {
            if (!(entity instanceof WolfEntity wolf)) {
                continue;
            }

            List<ItemStack> carriedLoot = CARRIED_LOOT.get(wolf.getUuid());
            if (carriedLoot == null || carriedLoot.isEmpty()) {
                continue;
            }

            if (!(wolf.getOwner() instanceof ServerPlayerEntity owner)
                    || wolf.squaredDistanceTo(owner) > OWNER_DELIVERY_RANGE_SQUARED) {
                continue;
            }

            ItemStack stack = carriedLoot.removeFirst();
            throwStackToOwner(wolf, owner, stack);

            if (carriedLoot.isEmpty()) {
                CARRIED_LOOT.remove(wolf.getUuid());
            }
        }
    }

    private static void throwStackToOwner(WolfEntity wolf, ServerPlayerEntity owner, ItemStack stack) {
        ServerWorld world = (ServerWorld) wolf.getEntityWorld();
        ItemEntity itemEntity = wolf.dropStack(world, stack);
        if (itemEntity == null) {
            return;
        }

        Vec3d direction = owner.getEyePos().subtract(itemEntity.getEntityPos()).normalize();
        itemEntity.setVelocity(direction.multiply(0.45).add(0.0, 0.12, 0.0));
        itemEntity.setOwner(owner.getUuid());
        itemEntity.setPickupDelay(10);
    }

    private static void dropCarriedLootOnWolfDeath(WolfEntity wolf) {
        List<ItemStack> carriedLoot = CARRIED_LOOT.remove(wolf.getUuid());
        if (carriedLoot == null) {
            return;
        }

        ServerWorld world = (ServerWorld) wolf.getEntityWorld();
        for (ItemStack stack : carriedLoot) {
            wolf.dropStack(world, stack);
        }
    }
}
