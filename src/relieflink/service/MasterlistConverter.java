package relieflink.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.Locale;
import relieflink.model.BarangayConfig;
import relieflink.model.Family;

/**
 * File converter for CSV and TSV resident masterlists.
 * Handles parsing, validation, mapping, and conversion into internal data structures.
 */
public class MasterlistConverter {

    public record ConversionResult(List<Family> records, int totalLines, int validRecordCount,
                                   int duplicateCount, int skippedCount, String message) {}

    /**
     * Converts a CSV or TSV file into validated, unique Family records.
     */
    public static ConversionResult convertFile(File file) throws IOException {
        return convertFile(file, BarangayConfig.fromSystemProperties());
    }

    public static ConversionResult convertFile(File file, BarangayConfig config) throws IOException {
        String fileName = file.getName().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".csv") && !fileName.endsWith(".tsv")) {
            throw new IOException("Only .csv and .tsv files are supported.");
        }
        List<Family> records = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int lineCount = 0;
        int converted = 0;
        int duplicates = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;

            int colId = 0, colHead = 1, colMembers = 2, colPurok = 3, colCenter = 4, colNeeds = 5, colStatus = 6, colSched = 7, colClaimed = 8;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                lineCount++;

                // Split by comma or semicolon or tab, handling quotes
                String[] parts = parseCsvLine(line);

                if (isHeader) {
                    isHeader = false;
                    // Check if line looks like header row
                    boolean hasHeaderKeywords = false;
                    for (int i = 0; i < parts.length; i++) {
                        String p = parts[i].toLowerCase();
                        if (p.contains("name") || p.contains("head")) { colHead = i; hasHeaderKeywords = true; }
                        else if (p.contains("id")) { colId = i; hasHeaderKeywords = true; }
                        else if (p.contains("member")) { colMembers = i; hasHeaderKeywords = true; }
                        else if (p.contains("purok") || p.contains("barangay")) { colPurok = i; hasHeaderKeywords = true; }
                        else if (p.contains("center") || p.contains("venue")) { colCenter = i; hasHeaderKeywords = true; }
                        else if (p.contains("need") || p.contains("item") || p.contains("package") || p.contains("due")) { colNeeds = i; hasHeaderKeywords = true; }
                        else if (p.contains("status")) { colStatus = i; hasHeaderKeywords = true; }
                        else if (p.contains("sched")) { colSched = i; hasHeaderKeywords = true; }
                        else if (p.contains("claim")) { colClaimed = i; hasHeaderKeywords = true; }
                    }
                    if (hasHeaderKeywords) {
                        continue; // Skip header row
                    }
                }

                if (parts.length < 2) {
                    skipped++;
                    continue;
                }

                try {
                    String id = getCol(parts, colId, "").trim().toUpperCase(Locale.ROOT);
                    String head = getCol(parts, colHead, "").trim();
                    String memberText = getCol(parts, colMembers, "");
                    if (id.isBlank() || head.isBlank() || memberText.isBlank()) {
                        skipped++;
                        continue;
                    }
                    int members = parseMembers(memberText);
                    String purok = getCol(parts, colPurok, "");
                    if (purok.isBlank()) {
                        purok = config.locationFor("Purok " + config.defaultPurok());
                    } else if (purok.toLowerCase(Locale.ROOT).startsWith("purok ")) {
                        purok = config.locationFor(purok);
                    } else if (!purok.toLowerCase(Locale.ROOT).contains(config.barangayName().toLowerCase(Locale.ROOT))
                            && !purok.toLowerCase(Locale.ROOT).startsWith("barangay ") && !purok.contains(",")) {
                        purok = config.locationFor("Purok " + purok);
                    }
                    String center = getCol(parts, colCenter, config.distributionVenue());
                    String needs = getCol(parts, colNeeds, "");
                    String status = getCol(parts, colStatus, "Ready for Claim");
                    String sched = getCol(parts, colSched, "Not scheduled");
                    String claimed = getCol(parts, colClaimed, "");

                    status = normalizeStatus(status);
                    if (!ids.add(id)) {
                        duplicates++;
                        continue;
                    }

                    Family f = new Family(id, head, members, purok, center, needs, status, sched, claimed);
                    records.add(f);
                    converted++;
                } catch (Exception ex) {
                    skipped++;
                }
            }
        }

        String msg = "Read " + lineCount + " non-empty row(s): " + converted + " valid record(s), "
                + duplicates + " duplicate ID(s), and " + skipped + " invalid or incomplete row(s) skipped.";
        return new ConversionResult(records, lineCount, converted, duplicates, skipped, msg);
    }

    /**
     * Exports the current masterlist to a UTF-8 CSV file.
     */
    public static void exportToCsv(File file, List<Family> families) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Write UTF-8 BOM so Excel opens it with correct formatting
            pw.write('\ufeff');
            pw.println("Beneficiary ID,Family Head / Resident,Members,Barangay / Purok,Distribution Venue,Items Due / Relief Package,Status,Schedule Date,Date Claimed");
            for (Family f : families) {
                pw.println(escapeCsv(f.id) + ","
                        + escapeCsv(f.head) + ","
                        + f.members + ","
                        + escapeCsv(f.barangay) + ","
                        + escapeCsv(f.center) + ","
                        + escapeCsv(f.needs) + ","
                        + escapeCsv(f.status) + ","
                        + escapeCsv(f.schedule) + ","
                        + escapeCsv(f.claimedDate));
            }
        }
    }

    private static String getCol(String[] parts, int idx, String defVal) {
        if (idx >= 0 && idx < parts.length && !parts[idx].isBlank()) {
            return parts[idx].trim();
        }
        return defVal;
    }

    private static int parseMembers(String str) {
        try {
            int val = Integer.parseInt(str.trim());
            if (val < 1 || val > 50) throw new IllegalArgumentException("Member count must be between 1 and 50.");
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Member count must be a whole number.");
        }
    }

    private static String normalizeStatus(String value) {
        String status = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        return switch (status) {
            case "", "ready", "ready for claim" -> "Ready for Claim";
            case "claimed", "released" -> "Claimed";
            case "scheduled" -> "Scheduled";
            case "pending", "pending verification", "verification needed" -> "Pending Verification";
            default -> throw new IllegalArgumentException("Unsupported status: " + value);
        };
    }

    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        char delimiter = line.contains("\t") ? '\t' : (line.contains(";") && !line.contains(",") ? ';' : ',');

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == delimiter && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }

    private static String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
