package io.qzz.iie.newitems;

/** Balance rules for the Na Sword's water reaction. */
final class NaSwordReactionRules {
    static final float TNT_EXPLOSION_POWER = 2.0F;
    static final float WET_PLAYER_REACTION_DAMAGE = 1.0F;

    private NaSwordReactionRules() {
    }

    static boolean shouldExplosionDamage(boolean isLivingEntity, boolean isPlayer) {
        return isLivingEntity && !isPlayer;
    }
}
