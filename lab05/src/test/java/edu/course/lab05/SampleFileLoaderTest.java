package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SampleFileLoaderTest {

    private final SampleFileLoader loader = new SampleFileLoader();

    @Test
    public void testValidFileWithCyrillicAndQuotes(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("valid.csv");
        List<String> lines = List.of(
            "id;label;source;featureCount;status",
            "S-101;cat;camera-1;128;READY",
            "S-102;\"собака;дворовая\";camera-2;256;PROCESSING" 
        );
        Files.write(file, lines, StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);
        
        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getValidRecords().size());
        assertEquals("собака;дворовая", result.getValidRecords().get(1).label()); 
    }

    @Test
    public void testVariousValidationErrors(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("mixed.csv");
        List<String> lines = List.of(
            "id;label;source;featureCount;status",
            "S-101;;camera-1;128;READY",                 
            "S-102;cat;camera-2;bad_number;READY",       
            "S-103;dog;camera-3;64;UNKNOWN",            
            "S-104;bird",                                
            "S-105;fish;camera-4;32;READY"               
        );
        Files.write(file, lines, StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getValidRecords().size());
        assertEquals("S-105", result.getValidRecords().get(0).id());
        
        assertEquals(4, result.getErrors().size());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.getField().equals("label")));
        assertTrue(result.getErrors().stream().anyMatch(e -> e.getField().equals("featureCount")));
        assertTrue(result.getErrors().stream().anyMatch(e -> e.getField().equals("status")));
        assertTrue(result.getErrors().stream().anyMatch(e -> e.getField().equals("row")));
    }

    @Test
    public void testMissingFileThrowsDataLoadingException() {
        Path missingFile = Path.of("does_not_exist.csv");

        DataLoadingException exception = assertThrows(DataLoadingException.class, () -> {
            loader.load(missingFile);
        });

        assertNotNull(exception.getCause(), "Исходная причина (cause) должна быть сохранена");
        assertTrue(exception.getMessage().contains("Cannot read"), "Сообщение должно содержать путь к файлу");
    }
}