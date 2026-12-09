package relieflink.model;

/**
 * Data model representing an affected resident or beneficiary family.
 */
public class Family {
    public String id;
    public String head;
    public int members;
    public String barangay;
    public String center;
    public String needs;
    public String status;
    public String schedule;
    public String claimedDate;

    /**
     * Standard constructor with default status and distribution schedule.
     */
    public Family(String id, String head, int members, String barangay, String center, String needs) {
        this(id, head, members, barangay, center, needs, "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", "");
    }

    /**
     * Complete constructor with all resident attributes.
     */
    public Family(String id, String head, int members, String barangay, String center, String needs, String status, String schedule, String claimedDate) {
        this.id = id;
        this.head = head;
        this.members = members;
        this.barangay = barangay;
        this.center = center;
        this.needs = needs;
        this.status = (status != null && !status.isBlank()) ? status : "Ready for Claim";
        this.schedule = (schedule != null && !schedule.isBlank()) ? schedule : "Oct 14, 2026 (8:00 AM - 12:00 PM)";
        this.claimedDate = (claimedDate != null) ? claimedDate : "";
    }

    /**
     * Checks if this family has already claimed their relief assistance pack.
     *
     * @return true if status is Claimed.
     */
    public boolean isClaimed() {
        return "Claimed".equalsIgnoreCase(status);
    }
}
