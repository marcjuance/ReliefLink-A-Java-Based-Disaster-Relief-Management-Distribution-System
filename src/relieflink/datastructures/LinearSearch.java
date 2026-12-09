package relieflink.datastructures;

import java.util.ArrayList;
import java.util.List;
import relieflink.model.Family;

/**
 * Explicit Linear Search implementation over SinglyLinkedList for resident records.
 * Traverses elements node-by-node in O(n) sequential order.
 */
public class LinearSearch {

    /**
     * Performs a linear search across the linked list matching resident name or family head.
     */
    public static List<Family> searchByName(SinglyLinkedList<Family> list, String query) {
        List<Family> matches = new ArrayList<>();
        if (list == null || query == null) return matches;
        String q = query.toLowerCase().trim();

        // Sequential linear traversal through the linked list
        for (Family f : list.traverse()) {
            if (f.head != null && f.head.toLowerCase().contains(q)) {
                matches.add(f);
            }
        }
        return matches;
    }

    /**
     * Performs a linear search across the linked list matching a specific resident ID.
     */
    public static Family searchById(SinglyLinkedList<Family> list, String id) {
        if (list == null || id == null) return null;
        String target = id.trim().toLowerCase();

        for (Family f : list.traverse()) {
            if (f.id != null && f.id.toLowerCase().equals(target)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Multi-criteria linear search evaluating keyword, status, and purok/location.
     */
    public static List<Family> searchMultiCriteria(
            SinglyLinkedList<Family> list,
            String keyword,
            String statusFilter,
            String purokFilter
    ) {
        List<Family> results = new ArrayList<>();
        if (list == null) return results;

        String kw = (keyword == null) ? "" : keyword.toLowerCase().trim();
        String status = (statusFilter == null) ? "ALL" : statusFilter.trim();
        String purok = (purokFilter == null) ? "ALL" : purokFilter.trim();

        // Sequential evaluation
        for (Family f : list.traverse()) {
            boolean matchKeyword = kw.isEmpty()
                    || (f.head != null && f.head.toLowerCase().contains(kw))
                    || (f.id != null && f.id.toLowerCase().contains(kw))
                    || (f.needs != null && f.needs.toLowerCase().contains(kw))
                    || (f.barangay != null && f.barangay.toLowerCase().contains(kw));

            boolean matchStatus = "ALL".equalsIgnoreCase(status)
                    || (f.status != null && f.status.equalsIgnoreCase(status));

            boolean matchPurok = "ALL".equalsIgnoreCase(purok)
                    || (f.barangay != null && f.barangay.toLowerCase().contains(purok.toLowerCase()));

            if (matchKeyword && matchStatus && matchPurok) {
                results.add(f);
            }
        }
        return results;
    }
}
