package io.qzz.iie.newitems;

import io.qzz.iie.ItemsTweaks;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.TintedParticleEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;

import java.util.List;

/**
 * A reactive sodium sword. Water or rain causes it to explode on contact, while
 * a wet wielder receives the reaction instead of the target.
 */
public final class NaSwordItem extends Item {
    public static final RegistryKey<Item> NA_SWORD_KEY = RegistryKey.of(
            RegistryKeys.ITEM,
            Identifier.of(ItemsTweaks.MOD_ID, "na_sword")
    );

    private static final long OXIDATION_INTERVAL_TICKS = 800L;
    private static final float REACTION_RADIUS = NaSwordReactionRules.TNT_EXPLOSION_POWER;
    private static final double REACTION_KNOCKBACK_RADIUS = REACTION_RADIUS * 2.0D;
    private static final double REACTION_KNOCKBACK_STRENGTH = 1.35D;

    /** Uses TNT damage rules for mobs while protecting players and terrain. */
    private static final ExplosionBehavior REACTION_EXPLOSION_BEHAVIOR = new ExplosionBehavior() {
        @Override
        public boolean shouldDamage(Explosion explosion, Entity entity) {
            return NaSwordReactionRules.shouldExplosionDamage(
                    entity instanceof LivingEntity,
                    entity instanceof PlayerEntity
            );
        }

        @Override
        public float getKnockbackModifier(Entity entity) {
            return 0.0F;
        }

        @Override
        public boolean canDestroyBlock(
                Explosion explosion,
                BlockView world,
                BlockPos pos,
                BlockState state,
                float power
        ) {
            return false;
        }
    };

    public NaSwordItem() {
        super(new Item.Settings()
                .registryKey(NA_SWORD_KEY)
                // This applies the native sword tool and weapon components, including sweeping attacks.
                // Iron's +2 material bonus plus 5 gives +7, or 8 total player attack damage.
                .sword(ToolMaterial.IRON, 5.0F, -2.4F)
                .maxDamage(80)
                .component(
                        DataComponentTypes.LORE,
                        new LoreComponent(List.of(Text.literal("沾水试试？").formatted(Formatting.RED)))
                ));
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.getEntityWorld() instanceof ServerWorld serverWorld) {
            handleEntityHit(serverWorld, target, attacker);
        }

        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
    }

    /** Applies the reaction for both living and non-living attack targets. */
    public static void handleEntityHit(ServerWorld world, Entity target, LivingEntity attacker) {
        boolean targetIsWet = target.isTouchingWaterOrRain();
        boolean playerIsWet = attacker instanceof PlayerEntity player && player.isTouchingWaterOrRain();

        if (!targetIsWet && !playerIsWet) {
            return;
        }

        Vec3d reactionPosition = triggerReaction(world, target, attacker);
        applyReactionKnockback(world, reactionPosition, attacker, playerIsWet ? attacker : null);
        if (playerIsWet) {
            PlayerEntity player = (PlayerEntity) attacker;
            player.damage(world, explosionDamage(attacker), NaSwordReactionRules.WET_PLAYER_REACTION_DAMAGE);
            // Use a three-dimensional direction from the explosion center, so elevation never suppresses recoil.
            applyGuaranteedKnockback(player, reactionPosition, attacker, 3.0D);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, EquipmentSlot slot) {
        if (!(entity instanceof PlayerEntity player)
                || world.getRegistryKey() != World.OVERWORLD
                || world.isRaining()
                || player.isTouchingWater()
                || world.getTime() % OXIDATION_INTERVAL_TICKS != 0L) {
            return;
        }

        stack.damage(1, player, slot);
    }

    private static DamageSource explosionDamage(LivingEntity attacker) {
        return attacker.getDamageSources().explosion(attacker, attacker);
    }

    private static Vec3d triggerReaction(ServerWorld world, Entity target, LivingEntity attacker) {
        // Explosions originate from the collision-box center instead of the entity's feet.
        Vec3d position = target.getBoundingBox().getCenter();
        world.createExplosion(
                attacker,
                explosionDamage(attacker),
                REACTION_EXPLOSION_BEHAVIOR,
                position,
                REACTION_RADIUS,
                false,
                World.ExplosionSourceType.TNT
        );

        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, position.x, position.y, position.z, 36, 0.65D, 0.65D, 0.65D, 0.12D);
        world.spawnParticles(
                TintedParticleEffect.create(ParticleTypes.FLASH, 1.0F, 0.9F, 0.15F),
                position.x,
                position.y,
                position.z,
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );
        return position;
    }

    /**
     * The visual explosion intentionally has no vanilla knockback so its fixed damage remains predictable.
     * Apply a three-dimensional blast impulse ourselves so entities above or below the target are still affected.
     */
    private static void applyReactionKnockback(
            ServerWorld world,
            Vec3d explosionCenter,
            LivingEntity attacker,
            Entity excludedEntity
    ) {
        Box range = new Box(explosionCenter, explosionCenter).expand(REACTION_KNOCKBACK_RADIUS);
        world.getOtherEntities(null, range, entity -> entity instanceof LivingEntity && entity != excludedEntity)
                .forEach(entity -> applyAttenuatedKnockback((LivingEntity) entity, explosionCenter, attacker));
    }

    private static void applyAttenuatedKnockback(
            LivingEntity entity,
            Vec3d explosionCenter,
            LivingEntity attacker
    ) {
        Vec3d entityCenter = entity.getBoundingBox().getCenter();
        double distance = entityCenter.distanceTo(explosionCenter);
        if (distance > REACTION_KNOCKBACK_RADIUS) {
            return;
        }

        double strength = REACTION_KNOCKBACK_STRENGTH * (1.0D - distance / REACTION_KNOCKBACK_RADIUS);
        applyKnockback(entity, explosionCenter, attacker, strength);
    }

    private static void applyGuaranteedKnockback(
            LivingEntity entity,
            Vec3d explosionCenter,
            LivingEntity attacker,
            double strength
    ) {
        applyKnockback(entity, explosionCenter, attacker, strength);
    }

    private static void applyKnockback(
            LivingEntity entity,
            Vec3d explosionCenter,
            LivingEntity attacker,
            double strength
    ) {
        Vec3d direction = entity.getBoundingBox().getCenter().subtract(explosionCenter);
        if (direction.lengthSquared() < 1.0E-6D) {
            direction = entity.getBoundingBox().getCenter().subtract(attacker.getBoundingBox().getCenter());
        }
        if (direction.lengthSquared() < 1.0E-6D) {
            direction = attacker.getRotationVec(1.0F).multiply(-1.0D);
        }

        Vec3d impulse = direction.normalize().multiply(strength);
        entity.addVelocity(impulse.x, impulse.y + Math.max(0.25D, strength * 0.35D), impulse.z);
    }
}
