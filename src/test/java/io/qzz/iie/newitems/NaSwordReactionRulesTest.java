package io.qzz.iie.newitems;

/** Lightweight balance regression test runnable without a Minecraft test harness. */
public final class NaSwordReactionRulesTest {
    private NaSwordReactionRulesTest() {
    }

    public static void main(String[] args) {
        assertEquals(2.0F, NaSwordReactionRules.TNT_EXPLOSION_POWER, "the TNT reaction power should be reduced");
        assertEquals(1.0F, NaSwordReactionRules.WET_PLAYER_REACTION_DAMAGE, "wet-player backlash should be reduced");
        assertTrue(NaSwordReactionRules.shouldExplosionDamage(true, false), "non-player living entities should take TNT damage");
        assertFalse(NaSwordReactionRules.shouldExplosionDamage(true, true), "players should not take TNT damage");
        assertFalse(NaSwordReactionRules.shouldExplosionDamage(false, false), "non-living entities should not take TNT damage");
    }

    private static void assertEquals(float expected, float actual, String message) {
        if (Float.compare(expected, actual) != 0) {
            throw new AssertionError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean value, String message) {
        assertTrue(!value, message);
    }
}
