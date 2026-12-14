package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SampleFileLoader {

    private static final String EXPECTED_HEADER = "id;label;source;featureCount;status";

    public LoadResult load(Path path) {
        List<Sample> validRecords = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                errors.add(new ValidationError(1, "file", "Файл пуст"));
                return new LoadResult(validRecords, errors);
            }
            if (!header.replace("\"", "").equals(EXPECTED_HEADER)) {
                errors.add(new ValidationError(1, "header", "Неверный формат заголовка"));
                return new LoadResult(validRecords, errors);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                parseRow(line, lineNumber, validRecords, errors);
            }
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        return new LoadResult(validRecords, errors);
    }

    private void parseRow(String line, int lineNumber, List<Sample> validRecords, List<ValidationError> errors) {
        List<String> fields = splitCsv(line);

        if (fields.size() != 5) {
            errors.add(new ValidationError(lineNumber, "row", "Ожидалось 5 полей, получено " + fields.size()));
            return;
        }

        String id = fields.get(0).trim();
        String label = fields.get(1).trim();
        String source = fields.get(2).trim();
        String featureCountStr = fields.get(3).trim();
        String statusStr = fields.get(4).trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Пустое поле"));
        }
        if (label.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "label", "Пустое поле"));
        }

        int featureCount = -1;
        try {
            featureCount = Integer.parseInt(featureCountStr);
            if (featureCount < 0) {
                errors.add(new ValidationError(lineNumber, "featureCount", "Отрицательное значение"));
            }
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "featureCount", "Неверное число"));
        }

        SampleStatus status = null;
        try {
            status = SampleStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "Неизвестный статус: " + statusStr));
        }

        if (errors.stream().anyMatch(err -> err.getLineNumber() == lineNumber)) {
            return;
        }

        validRecords.add(new Sample(id, label, source, featureCount, status));
    }

    private List<String> splitCsv(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes; 
            } else if (c == ';' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}