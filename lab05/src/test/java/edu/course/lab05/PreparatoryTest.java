package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PreparatoryTest {

    @Test
    public void testFilesAndNumberFormatException(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Integer> numbers = new ArrayList<>();
        NumberFormatException capturedException = null;

        for (String line : lines) {
            try {
                numbers.add(Integer.parseInt(line));
            } catch (NumberFormatException e) {
                capturedException = e;
            }
        }

        assertEquals(2, numbers.size(), "Должно быть успешно преобразовано ровно 2 числа");
        assertNotNull(capturedException, "Должно было быть перехвачено исключение NumberFormatException");
    }

    @Test
    void rejectsBadInteger() {
        assertThrows(NumberFormatException.class, () -> Integer.parseInt("bad"));
    }
}
