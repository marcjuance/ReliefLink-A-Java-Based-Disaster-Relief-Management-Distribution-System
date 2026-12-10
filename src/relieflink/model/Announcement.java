package relieflink.model;

/**
 * Data model representing an official Barangay announcement or relief operation advisory.
 */
public class Announcement {
    public String id;
    public String title;
    public String category;
    public String date;
    public String content;
    public String urgency;

    public Announcement(String id, String title, String category, String date, String content, String urgency) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.date = date;
        this.content = content;
        this.urgency = urgency;
    }
}
