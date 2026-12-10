package relieflink.datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Hash Table implementation with separate chaining for collision resolution.
 * Provides O(1) average time complexity for resident record lookups by ID.
 *
 * @param <K> Key type (e.g., Resident ID / Family ID)
 * @param <V> Value type (e.g., Family record)
 */
public class HashTable<K, V> {
    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int capacity;
    private int size;
    private static final float LOAD_FACTOR = 0.75f;

    @SuppressWarnings("unchecked")
    public HashTable(int initialCapacity) {
        this.capacity = Math.max(initialCapacity, 16);
        this.buckets = new Entry[this.capacity];
        this.size = 0;
    }

    public HashTable() {
        this(32);
    }

    private int hash(K key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return Math.abs(h % capacity);
    }

    public void put(K key, V value) {
        if (key == null) return;
        if ((float) (size + 1) / capacity > LOAD_FACTOR) {
            resize();
        }

        int bucketIndex = hash(key);
        Entry<K, V> current = buckets[bucketIndex];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        buckets[bucketIndex] = new Entry<>(key, value, buckets[bucketIndex]);
        size++;
    }

    public V get(K key) {
        if (key == null) return null;
        int bucketIndex = hash(key);
        Entry<K, V> current = buckets[bucketIndex];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public V remove(K key) {
        if (key == null) return null;
        int bucketIndex = hash(key);
        Entry<K, V> current = buckets[bucketIndex];
        Entry<K, V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    buckets[bucketIndex] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int newCapacity = capacity * 2;
        Entry<K, V>[] newBuckets = new Entry[newCapacity];

        for (int i = 0; i < capacity; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                Entry<K, V> next = current.next;
                int newIndex = Math.abs(current.key.hashCode() % newCapacity);
                current.next = newBuckets[newIndex];
                newBuckets[newIndex] = current;
                current = next;
            }
        }

        this.capacity = newCapacity;
        this.buckets = newBuckets;
    }

    public List<V> values() {
        List<V> list = new ArrayList<>();
        for (int i = 0; i < capacity; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                list.add(current.value);
                current = current.next;
            }
        }
        return list;
    }

    public List<K> keys() {
        List<K> list = new ArrayList<>();
        for (int i = 0; i < capacity; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                list.add(current.key);
                current = current.next;
            }
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        this.buckets = new Entry[capacity];
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return capacity;
    }
}
