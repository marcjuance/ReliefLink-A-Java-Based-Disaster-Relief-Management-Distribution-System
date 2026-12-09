package relieflink.datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom LIFO (Last-In-First-Out) Stack data structure.
 * Used for maintaining Undo and Redo histories of Administrator status interventions.
 *
 * @param <T> Element type stored on the stack.
 */
public class Stack<T> {

    /**
     * Internal node holding data and pointer to node below it.
     */
    public static class Node<T> {
        public T data;
        public Node<T> next;

        public Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public Stack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes a new element onto the top of the stack.
     * Time Complexity: O(1)
     *
     * @param value The value to push.
     */
    public void push(T value) {
        top = new Node<>(value, top);
        size++;
    }

    /**
     * Pops and removes the top element from the stack.
     * Time Complexity: O(1)
     *
     * @return The top value, or null if the stack is empty.
     */
    public T pop() {
        if (top == null) {
            return null;
        }
        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    /**
     * Peeks at the top element without removing it.
     * Time Complexity: O(1)
     *
     * @return The top value, or null if empty.
     */
    public T peek() {
        return (top == null) ? null : top.data;
    }

    /**
     * Checks if the stack is empty.
     *
     * @return true if empty, false otherwise.
     */
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * Returns the number of elements on the stack.
     *
     * @return Current stack size.
     */
    public int size() {
        return size;
    }

    /**
     * Clears all elements from the stack.
     */
    public void clear() {
        top = null;
        size = 0;
    }

    /**
     * Returns all elements currently on the stack from top to bottom.
     *
     * @return List containing stack elements.
     */
    public List<T> values() {
        List<T> list = new ArrayList<>();
        Node<T> current = top;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
}
