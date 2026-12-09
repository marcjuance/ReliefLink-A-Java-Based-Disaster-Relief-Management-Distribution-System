package relieflink.model;

/** One immutable event in the complete admin status intervention history. */
public record StatusHistoryEntry(
        String timestamp,
        String operation,
        String residentId,
        String residentName,
        String oldStatus,
        String newStatus,
        String oldClaimedDate,
        String newClaimedDate,
        String remarks
) {}
