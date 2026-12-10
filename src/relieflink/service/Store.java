package relieflink.service;

import javax.swing.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import relieflink.model.*;
import relieflink.datastructures.*;

/**
 * Main application service maintaining data structures:
 * - SinglyLinkedList: Stores the active barangay's resident masterlist.
 * - HashTable: O(1) resident lookup by ID.
 * - LinearSearch: Sequential searching by resident name, purok, and status.
 * - Stack: Undo and Redo operations for admin status adjustments.
 */
public class Store {
    public final BarangayConfig barangayConfig = BarangayConfig.fromSystemProperties();
    public final String BARANGAY_NAME = barangayConfig.fullName();
    public final String DISTRIBUTION_VENUE = barangayConfig.distributionVenue();

    // Required Custom Data Structures
    public SinglyLinkedList<Family> families = new SinglyLinkedList<>();
    public HashTable<String, Family> residentTable = new HashTable<>(128);
    public SinglyLinkedList<Announcement> announcements = new SinglyLinkedList<>();

    // Undo / Redo Stacks for Status Intervention
    public relieflink.datastructures.Stack<StatusAction> undoStack = new relieflink.datastructures.Stack<>();
    public relieflink.datastructures.Stack<StatusAction> redoStack = new relieflink.datastructures.Stack<>();
    public final List<StatusHistoryEntry> statusHistory = new ArrayList<>();

    public record ImportSummary(int importedCount, int duplicateSkippedCount, int invalidSkippedCount) {}

    public java.util.List<Audit> auditLogs = new ArrayList<>();
    public int nextFamily = 1001;
    public int nextAnnouncement = 101;

    public static Store create() {
        Store s = new Store();

        // 1. Official Barangay Advisories
        s.addAnnouncement(
                "🚨 TYPHOON RELIEF AID (AYUDA PHASE 2) - " + s.BARANGAY_NAME.toUpperCase() + " DISTRIBUTION",
                "EMERGENCY RELIEF OPERATION",
                "October 14, 2026",
                "To all residents of " + s.BARANGAY_NAME + ": Official disaster relief packages provided by the city social services office and emergency response office are ready for release at " + s.DISTRIBUTION_VENUE + ". Please use the search bar above to verify your relief goods allocation, items due, and claiming schedule. Kindly bring a valid government ID or Barangay Residency Certificate.",
                "URGENT"
        );
        s.addAnnouncement(
                "📦 RELIEF PACKAGE CONTENTS (AYUDA BREAKDOWN)",
                "BENEFICIARY AID SPECIFICATION",
                "October 13, 2026",
                "Standard Ayuda Food Pack: 10kg Commercial Rice, 6 cans Mega/555 Sardines, 4 cans Corned Beef, 6 packs Lucky Me Noodles, and 1 box Instant Coffee. Households with infants receive added Infant Milk Formula (0-12 mos), and Senior Citizen households receive maintenance multivitamins and oatmeal packs. Check your individual allocation in the status tracker.",
                "IMPORTANT"
        );
        s.addAnnouncement(
                "⚠️ SENIOR CITIZENS, PWD & PREGNANT MOTHERS PRIORITY LANE",
                "CLAIMING PROTOCOL",
                "October 12, 2026",
                "Express Priority Counters are reserved for senior citizens, PWDs, and nursing mothers at " + s.DISTRIBUTION_VENUE + ". Authorized representatives claiming on behalf of a family head must present an Authorization Letter and a photocopy of the beneficiary's ID.",
                "NOTICE"
        );
        s.addAnnouncement(
                "📞 " + s.BARANGAY_NAME.toUpperCase() + " HOTLINE & ON-SITE GRIEVANCE DESK",
                "PUBLIC ASSISTANCE",
                "October 11, 2026",
                "For status updates, missing masterlist appeals, or address corrections, visit the Help Desk at " + s.DISTRIBUTION_VENUE + " or call the Barangay Hall Hotline: " + s.barangayConfig.hotline() + ". Relief goods are strictly FREE of charge.",
                "INFO"
        );

        // 2. Preloaded sample residents for the configured barangay.
        s.seedSampleResidents();

        s.audit("ReliefLink: A Java-Based Disaster Relief Management Distribution System initialized.");
        return s;
    }

    private void seedSampleResidents() {
        // Data tuples: Name, Members, Purok, Needs/Items Due, Status, Schedule, ClaimedDate
        String[][] data = {
                {"Maria Santos", "5", "Purok Sunflower", "Food Pack A (10kg Rice, 6 Canned Goods, 6 Noodles) + Infant Milk", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Ramon Dela Cruz", "3", "Purok Riverside", "Food Pack B (5kg Rice, 4 Canned Goods) + Maintenance Medicine & Bottled Water", "Claimed", "Oct 13, 2026 (1:00 PM)", "2026-10-13 14:15"},
                {"Juanita Reyes", "4", "Purok Kasilingan", "Emergency Relief Pack (10kg Rice, Canned Meats, Hygiene Kit, Sleeping Mat)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Eduardo Bautista", "2", "Purok Pag-asa", "Senior Citizen Special Ayuda (5kg Rice, Oatmeal, Adult Milk, Multivitamins)", "Scheduled", "Oct 15, 2026 (9:00 AM - 11:30 AM)", ""},
                {"Lilibeth Alcantara", "6", "Purok Greenhills", "Family Survival Pack (15kg Rice, Assorted Canned Goods, 12 Noodles, First Aid Kit)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Roberto Garcia", "1", "Purok Carmen", "Solo Resident Relief Kit (5kg Rice, 4 Canned Goods, 4 Noodles, Bottled Water)", "Pending Verification", "Oct 16, 2026 (Requires Brgy Certificate)", ""},
                {"Analyn Flores", "4", "Purok Cabug", "Food Pack A (10kg Rice, 6 Canned Goods) + Hygiene Kit + Diapers (M)", "Claimed", "Oct 13, 2026 (10:00 AM)", "2026-10-13 10:45"},
                {"Domingo Mendoza", "5", "Purok Hermelinda", "Disaster Aid Pack (10kg Rice, 6 Sardines, 4 Tuna Flakes, 2 Sleeping Mats)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 4:00 PM)", ""},
                {"Teresa Guanzon", "3", "Purok Santol", "Food Pack B (5kg Rice, 4 Canned Sardines, 4 Noodles) + 1 Hygiene Kit", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Rodolfo Montelibano", "4", "Purok Rosas", "Family Relief Pack (10kg Rice, 6 Canned Goods, Coffee, 5L Water)", "Scheduled", "Oct 15, 2026 (1:00 PM - 4:00 PM)", ""},
                {"Josefa Alunan", "2", "Purok Sampaguita", "Senior Citizen Nutrition Pack (5kg Rice, Adult Milk, Canned Tuna, Oatmeal)", "Ready for Claim", "Oct 14, 2026 (9:00 AM - 12:00 PM)", ""},
                {"Benigno Locsin", "7", "Purok Bangkal", "Large Family Calamity Pack (20kg Rice, 12 Canned Goods, 12 Noodles, Hygiene Kit)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Corazon Villanueva", "3", "Purok Mahogany", "Standard Food Pack (10kg Rice, 6 Canned Goods, 6 Noodles)", "Claimed", "Oct 13, 2026 (11:30 AM)", "2026-10-13 11:30"},
                {"Danilo Araneta", "4", "Purok Sto. Niño", "Food Pack A (10kg Rice, 6 Canned Goods) + First Aid Kit", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Elena Yulo", "5", "Purok Orchids", "Food Pack A (10kg Rice, 6 Canned Goods) + Infant Milk & Diapers", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Felipe Gonzaga", "3", "Purok Bougainvillea", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles, Bottled Water 10L)", "Scheduled", "Oct 15, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Gloria Javellana", "2", "Purok Ilang-Ilang", "Senior Citizen Ayuda (5kg Rice, Maintenance Medicine, Adult Milk)", "Claimed", "Oct 13, 2026 (2:15 PM)", "2026-10-13 14:15"},
                {"Hector Lizares", "6", "Purok San Jose", "Heavy Relief Pack (15kg Rice, 10 Canned Goods, 10 Noodles, Blanket)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Imelda Gatuslao", "4", "Purok Masagana", "Standard Food Pack (10kg Rice, 6 Canned Goods, Coffee)", "Pending Verification", "Oct 16, 2026 (Pending Brgy Clearance)", ""},
                {"Jaime Cuenca", "3", "Purok Camia", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Kristine Hernaez", "5", "Purok Sunflower", "Food Pack A (10kg Rice, 6 Canned Goods, 6 Noodles) + Hygiene Kit", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Leonardo Regalado", "4", "Purok Kasilingan", "Emergency Food Aid (10kg Rice, 6 Canned Goods, 1 Sleeping Mat)", "Claimed", "Oct 13, 2026 (9:15 AM)", "2026-10-13 09:15"},
                {"Mercedes Kilayko", "2", "Purok Pag-asa", "Senior Citizen Pack (5kg Rice, Oatmeal, Milk, Multivitamins)", "Scheduled", "Oct 15, 2026 (9:00 AM - 11:30 AM)", ""},
                {"Nestor Gamboa", "6", "Purok Greenhills", "Family Relief Pack (15kg Rice, 8 Canned Goods, 12 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Olivia Sian", "3", "Purok Carmen", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Pablo Severino", "5", "Purok Cabug", "Food Pack A (10kg Rice, 6 Canned Goods) + Infant Nutrition Kit", "Pending Verification", "Oct 16, 2026 (Address Verification)", ""},
                {"Quirino Coscolluela", "4", "Purok Hermelinda", "Standard Relief Pack (10kg Rice, 6 Canned Sardines, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Rosario De la Rama", "3", "Purok Santol", "Food Pack B (5kg Rice, 4 Canned Tuna, 4 Noodles, Water)", "Claimed", "Oct 13, 2026 (3:45 PM)", "2026-10-13 15:45"},
                {"Salvador Valderrama", "7", "Purok Rosas", "Calamity Relief Pack (20kg Rice, 12 Canned Goods, 12 Noodles, First Aid)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Trinidad Claparols", "2", "Purok Sampaguita", "Senior Ayuda Pack (5kg Rice, Maintenance Meds, Adult Diapers)", "Scheduled", "Oct 15, 2026 (1:00 PM - 3:00 PM)", ""},
                {"Ursula Tinsay", "4", "Purok Bangkal", "Food Pack A (10kg Rice, 6 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Vicente Hilado", "5", "Purok Mahogany", "Standard Food Pack (10kg Rice, 6 Canned Goods) + 1 Hygiene Kit", "Claimed", "Oct 13, 2026 (10:30 AM)", "2026-10-13 10:30"},
                {"Wilma Lacson", "3", "Purok Sto. Niño", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles, Bottled Water)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Xavier Jayme", "4", "Purok Orchids", "Emergency Relief Pack (10kg Rice, 6 Canned Goods, Sleeping Mat)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Yolanda Misa", "2", "Purok Bougainvillea", "Senior Nutrition Pack (5kg Rice, Oatmeal, Adult Milk, Vitamins)", "Scheduled", "Oct 15, 2026 (10:00 AM - 12:00 PM)", ""},
                {"Zachary Varela", "6", "Purok Ilang-Ilang", "Family Calamity Pack (15kg Rice, 8 Canned Goods, 10 Noodles)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Amalia Treyes", "3", "Purok San Jose", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles)", "Claimed", "Oct 13, 2026 (4:10 PM)", "2026-10-13 16:10"},
                {"Bernardo Ledesma", "5", "Purok Masagana", "Food Pack A (10kg Rice, 6 Canned Goods) + Infant Milk Formula", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Carmela Golez", "4", "Purok Camia", "Standard Food Pack (10kg Rice, 6 Canned Sardines, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Dante Jalandoni", "3", "Purok Sunflower", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles, First Aid)", "Pending Verification", "Oct 16, 2026 (Validation Needed)", ""},
                {"Estelita Unson", "2", "Purok Kasilingan", "Senior Citizen Pack (5kg Rice, Maintenance Meds, Oatmeal)", "Ready for Claim", "Oct 14, 2026 (9:00 AM - 11:30 AM)", ""},
                {"Felix Gaston", "6", "Purok Pag-asa", "Heavy Relief Pack (15kg Rice, 10 Canned Goods, 10 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Gemma Hojilla", "4", "Purok Greenhills", "Food Pack A (10kg Rice, 6 Canned Goods) + Hygiene Kit", "Claimed", "Oct 13, 2026 (1:30 PM)", "2026-10-13 13:30"},
                {"Herminio Alisbo", "3", "Purok Carmen", "Food Pack B (5kg Rice, 4 Canned Tuna, 6 Noodles)", "Scheduled", "Oct 15, 2026 (8:00 AM - 11:00 AM)", ""},
                {"Isabel Montinola", "5", "Purok Cabug", "Family Food Pack (10kg Rice, 6 Canned Goods, Diapers Large)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Joaquin Kilayko", "4", "Purok Hermelinda", "Standard Relief Pack (10kg Rice, 6 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 4:00 PM)", ""},
                {"Lorna Gonzaga", "2", "Purok Santol", "Solo Senior Ayuda (5kg Rice, Adult Milk, Canned Fish, Oatmeal)", "Claimed", "Oct 13, 2026 (2:45 PM)", "2026-10-13 14:45"},
                {"Manuel Guingona", "6", "Purok Rosas", "Calamity Survival Pack (15kg Rice, 10 Canned Goods, Sleeping Mat)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Nieves Lopez", "3", "Purok Sampaguita", "Food Pack B (5kg Rice, 4 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""},
                {"Oscar Javellana", "5", "Purok Bangkal", "Food Pack A (10kg Rice, 6 Canned Goods, Infant Milk)", "Scheduled", "Oct 15, 2026 (1:00 PM - 4:00 PM)", ""},
                {"Perla Lizares", "4", "Purok Mahogany", "Standard Food Pack (10kg Rice, 6 Canned Goods, Hygiene Kit)", "Ready for Claim", "Oct 14, 2026 (8:00 AM - 12:00 PM)", ""},
                {"Rogelio Gamboa", "5", "Purok Sto. Niño", "Food Pack A (10kg Rice, 6 Canned Goods, 6 Noodles)", "Ready for Claim", "Oct 14, 2026 (1:00 PM - 5:00 PM)", ""}
        };

        List<String> configuredPuroks = barangayConfig.puroks();
        for (int rowIndex = 0; rowIndex < data.length; rowIndex++) {
            String[] r = data[rowIndex];
            String samplePurok = "Purok " + configuredPuroks.get(rowIndex % configuredPuroks.size());
            String purokFormatted = barangayConfig.locationFor(samplePurok);
            Family f = new Family(
                    "F-" + nextFamily++,
                    r[0],
                    Integer.parseInt(r[1]),
                    purokFormatted,
                    DISTRIBUTION_VENUE,
                    r[3],
                    r[4],
                    r[5],
                    r[6]
            );
            families.add(f);
            residentTable.put(f.id, f);
        }
    }

    public void addAnnouncement(String title, String category, String date, String content, String urgency) {
        Announcement a = new Announcement("A-" + nextAnnouncement++, title, category, date, content, urgency);
        announcements.add(a);
        audit("Posted advisory: " + title);
    }

    /**
     * O(1) Fast lookup using custom HashTable.
     */
    public Optional<Family> getResidentById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(residentTable.get(id.trim().toUpperCase()));
    }

    /**
     * Linear Search over SinglyLinkedList matching resident name.
     */
    public List<Family> linearSearchByName(String name) {
        return LinearSearch.searchByName(families, name);
    }

    /**
     * Linear Search over SinglyLinkedList matching multi-criteria filter.
     */
    public List<Family> linearSearchMultiCriteria(String keyword, String status, String purok) {
        return LinearSearch.searchMultiCriteria(families, keyword, status, purok);
    }

    /**
     * Admin Intervention: Updates a resident's status and packages.
     * Pushes to the Undo Stack so it can be reverted at any time!
     */
    public boolean updateResidentStatusByAdmin(String id, String newStatus, String newNeeds, String remarks) {
        Family f = getResidentById(id).orElse(null);
        if (f == null) f = LinearSearch.searchById(families, id);
        if (f == null) return false;
        return updateResidentDetailsByAdmin(id, id, f.head, newStatus, newNeeds, remarks);
    }

    /**
     * Updates a resident's identity and intervention details while keeping the
     * linked list and ID hash table indexed by the same unique, normalized ID.
     */
    public boolean updateResidentDetailsByAdmin(String originalId, String newId, String newName,
                                                String newStatus, String newNeeds, String remarks) {
        if (originalId == null || newId == null || newName == null
                || newId.isBlank() || newName.isBlank() || newStatus == null) return false;

        String oldKey = originalId.trim().toUpperCase(Locale.ROOT);
        String newKey = newId.trim().toUpperCase(Locale.ROOT);
        Family f = getResidentById(oldKey).orElse(null);
        if (f == null) f = LinearSearch.searchById(families, oldKey);
        if (f == null) return false;

        Family indexedAtNewId = getResidentById(newKey).orElse(null);
        if (indexedAtNewId != null && indexedAtNewId != f) return false;
        for (Family existing : families.traverse()) {
            if (existing != f && existing.id != null
                    && existing.id.trim().equalsIgnoreCase(newKey)) return false;
        }
        Family indexedAtOldId = getResidentById(oldKey).orElse(null);
        if (indexedAtOldId != null && indexedAtOldId != f) return false;

        String oldStatus = f.status;
        String oldNeeds = f.needs;
        String oldName = f.head;
        String oldClaimedDate = f.claimedDate == null ? "" : f.claimedDate;
        String time = now();
        String updatedNeeds = newNeeds != null && !newNeeds.isBlank() ? newNeeds : oldNeeds;
        String updatedClaimedDate = "Claimed".equalsIgnoreCase(newStatus)
                ? (oldClaimedDate.isBlank() ? time : oldClaimedDate)
                : "";

        if (!oldKey.equals(newKey)) residentTable.remove(oldKey);
        f.id = newKey;
        f.head = newName.trim();
        residentTable.put(newKey, f);

        StatusAction action = new StatusAction(f.id, f.head, oldStatus, newStatus,
                oldNeeds, updatedNeeds, oldClaimedDate, updatedClaimedDate, time, remarks);
        undoStack.push(action);
        redoStack.clear();

        f.status = newStatus;
        f.needs = updatedNeeds;
        f.claimedDate = updatedClaimedDate;

        statusHistory.add(new StatusHistoryEntry(time, "STATUS UPDATED", f.id, f.head,
                oldStatus, newStatus, oldClaimedDate, updatedClaimedDate, remarks));
        audit("Admin updated " + oldName + " (" + oldKey + ") to " + f.head + " (" + f.id
                + ") and set status to [" + newStatus + "]: " + remarks);
        return true;
    }
    /**
     * Undo last admin status change using Stack (LIFO).
     */
    public StatusAction undoStatusChange() {
        StatusAction action = undoStack.pop();
        if (action == null) return null;

        Family f = residentTable.get(action.residentId());
        if (f == null) f = LinearSearch.searchById(families, action.residentId());
        if (f != null) {
            f.status = action.oldStatus();
            f.needs = action.oldNeeds();
            f.claimedDate = action.oldClaimedDate();
        }

        redoStack.push(action);
        String time = now();
        statusHistory.add(new StatusHistoryEntry(time, "UNDO", action.residentId(), action.residentName(),
                action.newStatus(), action.oldStatus(), action.newClaimedDate(), action.oldClaimedDate(), action.remarks()));
        audit("UNDID status change for " + action.residentName() + " (" + action.residentId() + ")");
        return action;
    }

    /**
     * Redo last undone status change using Stack.
     */
    public StatusAction redoStatusChange() {
        StatusAction action = redoStack.pop();
        if (action == null) return null;

        Family f = residentTable.get(action.residentId());
        if (f == null) f = LinearSearch.searchById(families, action.residentId());
        if (f != null) {
            f.status = action.newStatus();
            f.needs = action.newNeeds();
            f.claimedDate = action.newClaimedDate();
        }

        undoStack.push(action);
        String time = now();
        statusHistory.add(new StatusHistoryEntry(time, "REDO", action.residentId(), action.residentName(),
                action.oldStatus(), action.newStatus(), action.oldClaimedDate(), action.newClaimedDate(), action.remarks()));
        audit("REDID status change for " + action.residentName() + " (" + action.residentId() + ")");
        return action;
    }

    /**
     * Replaces or appends validated CSV/TSV masterlist records.
     */
    public ImportSummary importRecords(List<Family> newRecords, boolean replaceExisting) {
        if (newRecords == null) newRecords = Collections.emptyList();
        if (replaceExisting) {
            families = new SinglyLinkedList<>();
            residentTable.clear();
            undoStack.clear();
            redoStack.clear();
        }

        Set<String> existingIds = new HashSet<>();
        for (Family existing : families.traverse()) {
            if (existing.id != null) existingIds.add(existing.id.trim().toUpperCase(Locale.ROOT));
        }
        int imported = 0;
        int duplicates = 0;
        int invalid = 0;
        for (Family f : newRecords) {
            if (f == null || f.id == null || f.id.isBlank() || f.head == null || f.head.isBlank()
                    || f.members < 1 || f.members > 50) {
                invalid++;
                continue;
            }
            if (!existingIds.add(f.id.trim().toUpperCase(Locale.ROOT))) {
                duplicates++;
                continue;
            }
            f.id = f.id.trim().toUpperCase(Locale.ROOT);
            families.add(f);
            residentTable.put(f.id, f);
            imported++;
        }
        audit("Imported " + imported + " CSV/TSV resident records; skipped " + duplicates
                + " duplicate ID(s) and " + invalid + " invalid record(s).");
        return new ImportSummary(imported, duplicates, invalid);
    }

    public String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public void audit(String action) {
        auditLogs.add(new Audit(now(), action));
    }
}
