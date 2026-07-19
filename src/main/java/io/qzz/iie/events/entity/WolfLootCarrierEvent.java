package io.qzz.iie.events.entity;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Tamed wolves collect the drops from their own kills and bring them to their owner.
 */
public final class WolfLootCarrierEvent {
    private static final double OWNER_DELIVERY_RANGE_SQUARED = 8.0 * 8.0;
    private static final int MAX_CARRIED_STACKS = 36;
    private static final Map<UUID, ServerWorld> ACTIVE_CARRIERS = new HashMap<>();

    private WolfLootCarrierEvent() {
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register(WolfLootCarrierEvent::onEntityDeath);
        ServerEntityEvents.ENTITY_LOAD.register(WolfLootCarrierEvent::onEntityLoad);
        ServerTickEvents.END_WORLD_TICK.register(WolfLootCarrierEvent::deliverLootToNearbyOwners);
    }

    private static void onEntityDeath(LivingEntity victim, DamageSource source) {
        if (victim instanceof WolfEntity wolf) {
            dropCarriedLootOnWolfDeath(wolf);
            return;
        }

    }

    private static void onEntityLoad(net.minecraft.entity.Entity entity, ServerWorld world) {
        if (entity instanceof WolfEntity wolf && !getStorage(wolf).isEmpty()) {
            ACTIVE_CARRIERS.put(wolf.getUuid(), world);
        }
    }

    /** Called by the loot-generation mixin before vanilla creates item entities. */
    public static Consumer<ItemStack> createLootConsumer(DamageSource source, Consumer<ItemStack> vanillaConsumer) {
        if (!(source.getAttacker() instanceof WolfEntity wolf) || !wolf.isTamed()) {
            return vanillaConsumer;
        }

        return stack -> {
            if (!tryCarryLoot(wolf, stack)) {
                vanillaConsumer.accept(stack);
            }
        };
    }

    /** Returns false when the wolf has no room, so vanilla can drop the item normally. */
    public static boolean tryCarryLoot(DamageSource source, ItemStack stack) {
        return source.getAttacker() instanceof WolfEntity wolf && wolf.isTamed() && tryCarryLoot(wolf, stack);
    }

    private static boolean tryCarryLoot(WolfEntity wolf, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }

        List<ItemStack> carriedLoot = getStorage(wolf);
        int remaining = stack.getCount();
        for (ItemStack carried : carriedLoot) {
            if (ItemStack.areItemsAndComponentsEqual(carried, stack)) {
                remaining -= Math.max(0, carried.getMaxCount() - carried.getCount());
            }
        }

        int requiredNewStacks = remaining <= 0 ? 0 : (int) Math.ceil((double) remaining / stack.getMaxCount());
        if (carriedLoot.size() + requiredNewStacks > MAX_CARRIED_STACKS) {
            return false;
        }

        int toStore = stack.getCount();
        for (ItemStack carried : carriedLoot) {
            if (!ItemStack.areItemsAndComponentsEqual(carried, stack) || toStore == 0) {
                continue;
            }
            int transfer = Math.min(toStore, carried.getMaxCount() - carried.getCount());
            carried.increment(transfer);
            toStore -= transfer;
        }
        while (toStore > 0) {
            int count = Math.min(toStore, stack.getMaxCount());
            carriedLoot.add(stack.copyWithCount(count));
            toStore -= count;
        }

        ACTIVE_CARRIERS.put(wolf.getUuid(), (ServerWorld) wolf.getEntityWorld());
        return true;
    }

    private static void deliverLootToNearbyOwners(ServerWorld world) {
        // Deliver one stack every half second. This makes the wolf visibly throw
        // its carried loot instead of instantly placing a large haul in inventory.
        if (world.getTime() % 10 != 0) {
            return;
        }

        for (var iterator = ACTIVE_CARRIERS.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<UUID, ServerWorld> entry = iterator.next();
            if (entry.getValue() != world) {
                continue;
            }

            if (!(world.getEntityAnyDimension(entry.getKey()) instanceof WolfEntity wolf)) {
                iterator.remove();
                continue;
            }

            List<ItemStack> carriedLoot = getStorage(wolf);
            if (carriedLoot.isEmpty()) {
                iterator.remove();
                continue;
            }

            if (!(wolf.getOwner() instanceof ServerPlayerEntity owner)
                    || wolf.squaredDistanceTo(owner) > OWNER_DELIVERY_RANGE_SQUARED) {
                continue;
            }

            ItemStack stack = carriedLoot.removeFirst();
            throwStackToOwner(wolf, owner, stack);

            if (carriedLoot.isEmpty()) {
                iterator.remove();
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
        ACTIVE_CARRIERS.remove(wolf.getUuid());
        List<ItemStack> carriedLoot = getStorage(wolf);

        ServerWorld world = (ServerWorld) wolf.getEntityWorld();
        for (ItemStack stack : carriedLoot) {
            wolf.dropStack(world, stack);
        }
        carriedLoot.clear();
    }

    private static List<ItemStack> getStorage(WolfEntity wolf) {
        return ((WolfLootStorage) wolf).itemsTweaks$getCarriedLoot();
    }
}
