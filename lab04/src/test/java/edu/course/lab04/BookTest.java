package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;

public class BookTest {

    @Test
    public void testBookEqualityInHashMap() {
        HashMap<Book, String> map = new HashMap<>();
        Book book1 = new Book("123-456", "Основы Java");
        Book book2 = new Book("123-456", "Основы Java (Переиздание)"); 

        map.put(book1, "Полка А");

        assertTrue(map.containsKey(book2), "HashMap должен найти ключ по логическому равенству (ISBN)");
        assertEquals("Полка А", map.get(book2));
    }

    @Test
    public void testBooksWithDifferentIsbnAreNotEqual() {
        Book book1 = new Book("111", "Java");
        Book book2 = new Book("222", "Java"); 

        assertNotEquals(book1, book2, "Книги с разными ISBN не должны быть равны");
    }
}