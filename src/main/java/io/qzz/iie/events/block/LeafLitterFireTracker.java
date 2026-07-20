package io.qzz.iie.events.block;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/** Tracks loaded leaf-litter item entities without performing world-wide entity queries. */
final class LeafLitterFireTracker {
    private final int fireThreshold;
    private final Set<UUID> trackedEntityIds = new HashSet<>();
    private final Set<Long> triggeredPositions = new HashSet<>();

    LeafLitterFireTracker(int fireThreshold) {
        this.fireThreshold = fireThreshold;
    }

    void track(UUID entityId) {
        trackedEntityIds.add(entityId);
    }

    Set<Long> findNewlyTriggeredPositions(Function<UUID, Snapshot> snapshotLookup) {
        Map<Long, Integer> countsByPosition = new HashMap<>();
        for (Iterator<UUID> iterator = trackedEntityIds.iterator(); iterator.hasNext(); ) {
            Snapshot snapshot = snapshotLookup.apply(iterator.next());
            if (snapshot == null || snapshot.itemCount() <= 0) {
                iterator.remove();
                continue;
            }
            countsByPosition.merge(snapshot.position(), snapshot.itemCount(), Integer::sum);
        }

        triggeredPositions.removeIf(position -> countsByPosition.getOrDefault(position, 0) < fireThreshold);

        Set<Long> newlyTriggeredPositions = new HashSet<>();
        for (Map.Entry<Long, Integer> entry : countsByPosition.entrySet()) {
            if (entry.getValue() >= fireThreshold && triggeredPositions.add(entry.getKey())) {
                newlyTriggeredPositions.add(entry.getKey());
            }
        }
        return newlyTriggeredPositions;
    }

    boolean isEmpty() {
        return trackedEntityIds.isEmpty() && triggeredPositions.isEmpty();
    }

    record Snapshot(long position, int itemCount) {
    }
}
