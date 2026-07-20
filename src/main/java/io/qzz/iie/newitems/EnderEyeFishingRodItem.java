package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import io.qzz.iie.events.item.EnderEyeFishingRodTetherEvent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;
import net.minecraft.registry.tag.StructureTags;

import java.util.List;

/** Throws a vanilla eye of ender that pulls its user through the air while it flies. */
public final class EnderEyeFishingRodItem extends Item {
    public static final RegistryKey<Item> ENDER_EYE_FISHING_ROD_KEY = RegistryKey.of(
            RegistryKeys.ITEM,
            Identifier.of(ItemsTweaks.MOD_ID, "ender_eye_fishing_rod")
    );

    public EnderEyeFishingRodItem() {
        super(new Item.Settings()
                .registryKey(ENDER_EYE_FISHING_ROD_KEY)
                .maxCount(1)
                .component(
                        DataComponentTypes.LORE,
                        new LoreComponent(List.of(Text.literal("带你飞到要塞！！！").formatted(Formatting.RED)))
                ));
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
            var strongholdPos = serverWorld.locateStructure(
                    StructureTags.EYE_OF_ENDER_LOCATED,
                    serverPlayer.getBlockPos(),
                    100,
                    false
            );
            if (strongholdPos == null) {
                return ActionResult.CONSUME;
            }

            EyeOfEnderEntity eye = new EyeOfEnderEntity(
                    serverWorld,
                    serverPlayer.getX(),
                    getSafeFlightY(serverWorld, serverPlayer.getX(), serverPlayer.getZ()),
                    serverPlayer.getZ()
            );
            eye.setItem(new ItemStack(Items.ENDER_EYE));
            // Match the vanilla eye's stronghold-search trajectory rather than the player's look direction.
            eye.initTargetPos(Vec3d.of(strongholdPos));
            serverWorld.spawnEntity(eye);
            EnderEyeFishingRodTetherEvent.attach(serverPlayer, eye, serverWorld, strongholdPos);
            // The magical rod is a single-use conversion: after launching, it becomes a normal fishing rod.
            serverPlayer.setStackInHand(hand, new ItemStack(Items.FISHING_ROD));

            serverWorld.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.ENTITY_ENDER_EYE_LAUNCH,
                    SoundCategory.PLAYERS,
                    0.8F,
                    1.0F
            );
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(this));
        }

        return ActionResult.SUCCESS;
    }

    private static double getSafeFlightY(ServerWorld world, double x, double z) {
        int terrainY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        return Math.max(101.0D, terrainY + 4.0D);
    }
}
