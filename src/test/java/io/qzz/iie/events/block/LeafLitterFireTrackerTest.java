package io.qzz.iie.events.block;

import java.util.Map;
import java.util.UUID;

/** Lightweight regression test runnable without a Minecraft test harness. */
public final class LeafLitterFireTrackerTest {
    private static final UUID FIRST_ENTITY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND_ENTITY = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final long PILE_POSITION = 123L;

    private LeafLitterFireTrackerTest() {
    }

    public static void main(String[] args) {
        LeafLitterFireTracker tracker = new LeafLitterFireTracker(128);
        tracker.track(FIRST_ENTITY);
        tracker.track(SECOND_ENTITY);

        assertEquals(
                java.util.Set.of(PILE_POSITION),
                tracker.findNewlyTriggeredPositions(entityId -> Map.of(
                        FIRST_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64),
                        SECOND_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64)
                ).get(entityId)),
                "two stacks at one position should trigger once"
        );
        assertEquals(
                java.util.Set.of(),
                tracker.findNewlyTriggeredPositions(entityId -> Map.of(
                        FIRST_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64),
                        SECOND_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64)
                ).get(entityId)),
                "an unchanged pile must not retrigger"
        );
        assertEquals(
                java.util.Set.of(),
                tracker.findNewlyTriggeredPositions(entityId -> Map.of(
                        FIRST_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 127)
                ).get(entityId)),
                "a sub-threshold pile must clear its triggered state"
        );
        assertEquals(
                java.util.Set.of(PILE_POSITION),
                tracker.findNewlyTriggeredPositions(entityId -> Map.of(
                        FIRST_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 128)
                ).get(entityId)),
                "a pile should trigger again after falling below the threshold"
        );
        tracker.findNewlyTriggeredPositions(entityId -> null);
        assertTrue(tracker.isEmpty(), "removed entities should clear all tracked state");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }
}
