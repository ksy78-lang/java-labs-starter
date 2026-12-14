package edu.course.lab04;


public class ChainedHashTable {

    private static class Node {
        final SampleId key;
        DataSample value;
        Node next;

        Node(SampleId key, DataSample value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    
    private Node[] table;
    private int size;

    public ChainedHashTable() {
        this.table = new Node[16];
        this.size = 0;
    }

    private int getBucketIndex(SampleId key) {
        return Math.abs(key.hashCode() % table.length);
    }
    public void put(SampleId key, DataSample value) {
        if (key == null) {
            throw new IllegalArgumentException("Ключ не может быть null");
        }

        int index = getBucketIndex(key);
        Node current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return; 
            }
            current = current.next;
        }
        Node newNode = new Node(key, value, table[index]);
        table[index] = newNode;
        size++;
    }

    public DataSample get(SampleId key) {
        if (key == null) {
            return null;
        }

        int index = getBucketIndex(key);
        Node current = table[index];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }

        return null;
    }

    public int size() {
        return size;
    }
}
