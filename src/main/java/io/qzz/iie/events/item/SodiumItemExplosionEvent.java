package io.qzz.iie.events.item;

import io.qzz.iie.newitems.NaGrainItem;
import io.qzz.iie.newitems.NaSwordItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** Causes dropped sodium items to react with rain or water like an end crystal. */
public final class SodiumItemExplosionEvent {
    private static final float END_CRYSTAL_EXPLOSION_POWER = 6.0F;
    private static final Map<ServerWorld, Set<UUID>> TRACKED_SODIUM_ITEMS = new WeakHashMap<>();

    private SodiumItemExplosionEvent() {
    }

    public static void registerEvents() {
        ServerEntityEvents.ENTITY_LOAD.register(SodiumItemExplosionEvent::trackSodiumItem);
        ServerTickEvents.END_WORLD_TICK.register(SodiumItemExplosionEvent::reactToWaterAndRain);
    }

    private static void trackSodiumItem(Entity entity, ServerWorld world) {
        if (entity instanceof ItemEntity itemEntity && isSodiumItem(itemEntity)) {
            TRACKED_SODIUM_ITEMS.computeIfAbsent(world, ignored -> new HashSet<>()).add(itemEntity.getUuid());
        }
    }

    private static void reactToWaterAndRain(ServerWorld world) {
        Set<UUID> trackedItems = TRACKED_SODIUM_ITEMS.get(world);
        if (trackedItems == null || trackedItems.isEmpty()) {
            return;
        }

        for (var iterator = trackedItems.iterator(); iterator.hasNext(); ) {
            Entity entity = world.getEntity(iterator.next());
            if (!(entity instanceof ItemEntity itemEntity) || itemEntity.isRemoved() || !isSodiumItem(itemEntity)) {
                iterator.remove();
                continue;
            }

            if (!itemEntity.isTouchingWaterOrRain()) {
                continue;
            }

            Vec3d position = itemEntity.getBoundingBox().getCenter();
            // This exactly matches EndCrystalEntity's power and explosion source type.
            itemEntity.discard();
            world.createExplosion(
                    itemEntity,
                    null,
                    null,
                    position.x,
                    position.y,
                    position.z,
                    END_CRYSTAL_EXPLOSION_POWER,
                    false,
                    World.ExplosionSourceType.BLOCK
            );
            iterator.remove();
        }
    }

    private static boolean isSodiumItem(ItemEntity itemEntity) {
        return itemEntity.getStack().getItem() instanceof NaGrainItem
                || itemEntity.getStack().getItem() instanceof NaSwordItem;
    }
}
