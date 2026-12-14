package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private final SampleAnalytics analytics = new SampleAnalytics();

    private List<Sample> sampleData() {
        return List.of(
                new Sample("s3", "cat", "web", 10, SampleStatus.READY),
                new Sample("s1", "dog", "camera", 5, SampleStatus.FAILED),
                new Sample("s2", "bird", "web", 5, SampleStatus.READY)
        );
    }

    @Test
    void countByStatusGroupsCorrectly() {
        Map<SampleStatus, Integer> counts = analytics.countByStatus(sampleData());
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.FAILED));
        assertNull(counts.get(SampleStatus.PROCESSING));
    }

    @Test
    void findUniqueSourcesReturnsUniqueValuesInOrder() {
        Set<String> sources = analytics.findUniqueSources(sampleData());
        assertEquals(Set.of("web", "camera"), sources);
        assertEquals(List.of("web", "camera"), List.copyOf(sources));
    }

    @Test
    void sortByFeatureCountAndIdDoesNotModifyOriginalList() {
        List<Sample> original = sampleData();
        List<Sample> sorted = analytics.sortByFeatureCountAndId(original);

        assertEquals(List.of("s1", "s2", "s3"), List.of(sorted.get(0).id(), sorted.get(1).id(), sorted.get(2).id()));
        assertEquals("s3", original.get(0).id());
    }

    @Test
    void copyAllCopiesFromSubtypeCollectionToSupertypeCollection() {
        List<Integer> integers = List.of(1, 2, 3);
        List<Number> numbers = new java.util.ArrayList<>();

        CollectionUtils.copyAll(integers, numbers);
        assertEquals(List.of(1, 2, 3), numbers);
    }
}