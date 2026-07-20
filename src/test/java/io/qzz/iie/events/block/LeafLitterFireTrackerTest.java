package io.qzz.iie.events.block;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lightweight regression tests that do not require a Minecraft test harness. */
public final class LeafLitterFireTrackerTest {
    private static final UUID FIRST_ENTITY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND_ENTITY = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final long PILE_POSITION = 123L;

    @Test
    void triggersOnceForAnUnchangedPile() {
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
    }

    @Test
    void reArmsAfterThePileFallsBelowTheThreshold() {
        LeafLitterFireTracker tracker = new LeafLitterFireTracker(128);
        tracker.track(FIRST_ENTITY);
        tracker.track(SECOND_ENTITY);

        tracker.findNewlyTriggeredPositions(entityId -> Map.of(
                FIRST_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64),
                SECOND_ENTITY, new LeafLitterFireTracker.Snapshot(PILE_POSITION, 64)
        ).get(entityId));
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
    }

    @Test
    void removesStaleTrackedEntities() {
        LeafLitterFireTracker tracker = new LeafLitterFireTracker(128);
        tracker.track(FIRST_ENTITY);
        tracker.findNewlyTriggeredPositions(entityId -> null);
        assertTrue(tracker.isEmpty(), "removed entities should clear all tracked state");
    }
}
