package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void boxWorksWithString() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());

        box.set("world");
        assertEquals("world", box.get());
    }

    @Test
    void boxWorksWithInteger() {
        Box<Integer> box = new Box<>(10);
        // box.set("25"); // String нельзя передать в Box<Integer>.
        assertEquals(10, box.get());

        box.set(25);
        assertEquals(25, box.get());
    }
}
