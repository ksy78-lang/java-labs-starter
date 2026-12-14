package edu.course.lab05;

import java.util.List;

public final class LoadResult {
    private final List<Sample> validRecords;
    private final List<ValidationError> errors;

    public LoadResult(List<Sample> validRecords, List<ValidationError> errors) {
        this.validRecords = validRecords;
        this.errors = errors;
    }

    public List<Sample> getValidRecords() { return validRecords; }
    public List<ValidationError> getErrors() { return errors; }
}