package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class Stack<T> {
    private final List<T> storage = new ArrayList<>();

    public void push(T value) {
        Objects.requireNonNull(value, "Stack does not allow null values");
        storage.add(value);
    }

    public T pop() {
        if (storage.isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        return storage.remove(storage.size() - 1);
    }

    public T peek() {
        if (storage.isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        return storage.get(storage.size() - 1);
    }

    public int size() {
        return storage.size();
    }

    public boolean isEmpty() {
        return storage.isEmpty();
    }
}