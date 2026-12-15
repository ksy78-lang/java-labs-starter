package edu.course.lab07;

import edu.course.lab07.Observation;
import edu.course.lab07.DataAnalytics;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    @Test
    void returnsEmptyListWhenNoStatusMatches() {
        var photos = List.of(new Observation("READY", "cat", "camera",16));
        var result = DataAnalytics.filterByStatus(photos, "WAITING");

        assertTrue(result.isEmpty());
    }

@Test
void normalizesAndSortsLabels() {
    var photos = List.of(
            new Observation("READY", "  Dog  ", "camera", 16),
            new Observation("READY", "Cat", "camera",16)
    );
    var result = DataAnalytics.normalizedLabels(photos);

    assertEquals(List.of("cat", "dog"), result);
}

@Test
void countsObservationsBySource() {
    var photos = List.of(
            new Observation("READY", "cat", "camera",16),
            new Observation("WAITING", "dog", "archive",164),
            new Observation("READY", "bird", "camera",165)
    );
    var result = DataAnalytics.countBySource(photos);

    assertEquals(Map.of("camera", 2L, "archive", 1L), result);
}
 
@Test
void returnsEmptyOptionalForEmptyList() {
    var result = DataAnalytics.maxByFeatureCount(List.of());

    assertTrue(result.isEmpty());
}

    @Test
    void returnsObservationWithMostFeatures() {
        var first = new Observation("READY", "cat", "camera", 32);
        var second = new Observation("READY", "dog", "archive", 128);
        var third = new Observation("READY", "bird", "camera", 64);

        var result = DataAnalytics.maxByFeatureCount(List.of(first, second, third));

        assertEquals(Optional.of(second), result);
}

@Test
void sortsByFeatureCountAndLabelWithoutChangingInput() {
    var dog = new Observation("READY", "dog", "camera", 32);
    var bird = new Observation("READY", "bird", "camera", 128);
    var cat = new Observation("READY", "cat", "camera", 32);

    var photos = new ArrayList<>(List.of(dog, bird, cat));
    var before = new ArrayList<>(photos);

    var result = DataAnalytics.sortByFeatureCountAndLabel(photos);

    assertEquals(List.of(cat, dog, bird), result);
    assertEquals(before, photos);
}

@Test
void keepsMatchingObservationsInInputOrder() {
    var cat = new Observation("READY", "cat", "camera", 32);
    var dog = new Observation("WAITING", "dog", "archive", 64);
    var bird = new Observation("READY", "bird", "camera", 128);

    var result = DataAnalytics.filterByStatus(List.of(cat, dog, bird), "READY");

    assertEquals(List.of(cat, bird), result);
}

    @Test
    void averagesFeatureCountBySource() {
        var photos = List.of(
                new Observation("READY", "cat", "camera", 32),
                new Observation("READY", "dog", "camera", 33),
                new Observation("WAITING", "bird", "archive", 64)
        );

        var result = DataAnalytics.averageFeatureCountBySource(photos);

        assertEquals(Map.of("camera", 32.5, "archive", 64.0), result);
    }
}
