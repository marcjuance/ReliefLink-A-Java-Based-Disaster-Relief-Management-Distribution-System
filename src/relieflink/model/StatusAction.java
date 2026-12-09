package relieflink.model;

/**
 * Snapshot of an admin status or allocation change, including both exact claimed-date values for Undo/Redo.
 */
public record StatusAction(
        String residentId,
        String residentName,
        String oldStatus,
        String newStatus,
        String oldNeeds,
        String newNeeds,
        String oldClaimedDate,
        String newClaimedDate,
        String timestamp,
        String remarks
) {
    public String description() {
        return "Updated " + residentName + " (" + residentId + ") from [" + oldStatus + "] to [" + newStatus + "]";
    }
}
