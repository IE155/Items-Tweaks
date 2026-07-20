package io.qzz.iie.newitems;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lightweight balance regression tests that do not require a Minecraft test harness. */
public final class NaSwordReactionRulesTest {
    @Test
    void usesTheReducedTntPower() {
        assertEquals(2.0F, NaSwordReactionRules.TNT_EXPLOSION_POWER, "the TNT reaction power should be reduced");
    }

    @Test
    void reducesWetPlayerBacklash() {
        assertEquals(1.0F, NaSwordReactionRules.WET_PLAYER_REACTION_DAMAGE, "wet-player backlash should be reduced");
    }

    @Test
    void onlyDamagesNonPlayerLivingEntities() {
        assertTrue(NaSwordReactionRules.shouldExplosionDamage(true, false), "non-player living entities should take TNT damage");
        assertFalse(NaSwordReactionRules.shouldExplosionDamage(true, true), "players should not take TNT damage");
        assertFalse(NaSwordReactionRules.shouldExplosionDamage(false, false), "non-living entities should not take TNT damage");
    }
}
