package relieflink.datastructures;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Custom Singly Linked List data structure.
 * Used for maintaining dynamic lists of resident masterlist records and announcements.
 *
 * @param <T> The element type stored in the list.
 */
public class SinglyLinkedList<T> {

    /**
     * Internal node holding data and pointer to the next node.
     */
    public static class Node<T> {
        public T data;
        public Node<T> next;

        public Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> head;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Appends an element to the end of the singly linked list.
     * Time Complexity: O(n) or O(1) if maintained tail, here traverses to end.
     *
     * @param value The value to add.
     */
    public void add(T value) {
        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
        } else {
            Node<T> current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    /**
     * Removes the first element that satisfies the given predicate.
     *
     * @param predicate Condition to test elements against.
     * @return true if an element was removed, false otherwise.
     */
    public boolean removeIf(Predicate<T> predicate) {
        Node<T> previous = null;
        Node<T> current = head;

        while (current != null) {
            if (predicate.test(current.data)) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    /**
     * Finds and returns the first element matching the predicate.
     *
     * @param predicate Search condition.
     * @return Matching element, or null if not found.
     */
    public T find(Predicate<T> predicate) {
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.data)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Traverses the linked list from head to tail and returns elements in sequential order.
     *
     * @return List containing all elements.
     */
    public List<T> traverse() {
        List<T> resultList = new ArrayList<>();
        Node<T> current = head;
        while (current != null) {
            resultList.add(current.data);
            current = current.next;
        }
        return resultList;
    }

    /**
     * Returns the current number of elements in the linked list.
     *
     * @return Current size.
     */
    public int size() {
        return size;
    }

    /**
     * Checks if the linked list is empty.
     *
     * @return true if empty, false otherwise.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Clears all nodes from the linked list.
     */
    public void clear() {
        head = null;
        size = 0;
    }
}
