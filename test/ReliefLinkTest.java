import java.util.List;
import relieflink.datastructures.HashTable;
import relieflink.datastructures.LinearSearch;
import relieflink.datastructures.SinglyLinkedList;
import relieflink.datastructures.Stack;
import relieflink.model.Family;
import relieflink.model.StatusAction;
import relieflink.service.Store;

public class ReliefLinkTest {
    public static void main(String[] args) {
        testLinkedList();
        testHashTable();
        testLinearSearch();
        testStackUndoRedo();
        testStoreStatusUndoRedoRestoresClaimDate();
        System.out.println("All ReliefLink data structure tests passed (Linked List, Hash Table, Linear Search, Stack Undo/Redo).");
    }

    static void testLinkedList() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.add("Resident A");
        list.add("Resident B");
        if (list.size() != 2 || !"Resident B".equals(list.find(x -> x.equals("Resident B")))) {
            throw new AssertionError("Linked list test failed");
        }
        list.removeIf(x -> x.equals("Resident A"));
        if (list.size() != 1) throw new AssertionError("Linked list removal failed");
    }

    static void testHashTable() {
        HashTable<String, String> table = new HashTable<>();
        table.put("F-1001", "Maria Santos");
        table.put("F-1002", "Ramon Dela Cruz");
        if (!"Maria Santos".equals(table.get("F-1001"))) throw new AssertionError("HashTable get failed");
        if (!table.containsKey("F-1002")) throw new AssertionError("HashTable containsKey failed");
        if (table.size() != 2) throw new AssertionError("HashTable size failed");
        table.remove("F-1001");
        if (table.get("F-1001") != null || table.size() != 1) throw new AssertionError("HashTable removal failed");
    }

    static void testLinearSearch() {
        SinglyLinkedList<Family> list = new SinglyLinkedList<>();
        Family f1 = new Family("F-1001", "Maria Santos", 5, "Mansilingan (Purok Sunflower)", "Gym", "Food Pack", "Ready for Claim", "Now", "");
        Family f2 = new Family("F-1002", "Ramon Dela Cruz", 3, "Mansilingan (Purok Riverside)", "Gym", "Food Pack", "Claimed", "Now", "");
        list.add(f1);
        list.add(f2);

        List<Family> byName = LinearSearch.searchByName(list, "Santos");
        if (byName.size() != 1 || !byName.get(0).head.equals("Maria Santos")) {
            throw new AssertionError("Linear search by name failed");
        }

        Family byId = LinearSearch.searchById(list, "F-1002");
        if (byId == null || !byId.head.equals("Ramon Dela Cruz")) {
            throw new AssertionError("Linear search by ID failed");
        }
    }

    static void testStackUndoRedo() {
        Stack<StatusAction> undoStack = new Stack<>();
        StatusAction action = new StatusAction("F-1001", "Maria Santos", "Scheduled", "Ready for Claim", "Food Pack", "Food Pack", "", "", "Now", "Verified");
        undoStack.push(action);
        if (undoStack.size() != 1) throw new AssertionError("Stack push failed");
        StatusAction popped = undoStack.pop();
        if (popped == null || !popped.residentId().equals("F-1001") || undoStack.size() != 0) {
            throw new AssertionError("Stack LIFO pop failed");
        }
    }

    static void testStoreStatusUndoRedoRestoresClaimDate() {
        Store store = Store.create();
        Family claimedResident = store.getResidentById("F-1002").orElseThrow();
        String originalClaimedDate = claimedResident.claimedDate;
        String originalNeeds = claimedResident.needs;

        if (!store.updateResidentStatusByAdmin("F-1002", "Scheduled", "Updated relief pack", "Regression test")) {
            throw new AssertionError("Status update failed for existing resident");
        }
        if (!claimedResident.claimedDate.isEmpty()) {
            throw new AssertionError("Moving away from Claimed should clear claimed date");
        }

        store.undoStatusChange();
        if (!"Claimed".equals(claimedResident.status)
                || !originalNeeds.equals(claimedResident.needs)
                || !originalClaimedDate.equals(claimedResident.claimedDate)) {
            throw new AssertionError("Undo did not restore the original claimed date and resident values");
        }

        store.redoStatusChange();
        if (!"Scheduled".equals(claimedResident.status)
                || !"Updated relief pack".equals(claimedResident.needs)
                || !claimedResident.claimedDate.isEmpty()) {
            throw new AssertionError("Redo did not restore the updated resident values");
        }

        if (!store.updateResidentStatusByAdmin("F-1002", "Pending Verification", "", "Blank package input")) {
            throw new AssertionError("Status update with blank optional package failed");
        }
        if (!"Updated relief pack".equals(claimedResident.needs)) {
            throw new AssertionError("Blank package input should leave the existing package unchanged");
        }
        store.undoStatusChange();
        store.redoStatusChange();
        if (!"Updated relief pack".equals(claimedResident.needs)) {
            throw new AssertionError("Redo should preserve the effective package when the submitted field was blank");
        }
    }
}
