package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<Sample> samples) {
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (Sample sample : samples) {
            SampleStatus status = sample.status();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public Set<String> findUniqueSources(List<Sample> samples) {
        Set<String> sources = new LinkedHashSet<>();
        for (Sample sample : samples) {
            sources.add(sample.source());
        }
        return sources;
    }

    public List<Sample> sortByFeatureCountAndId(List<Sample> samples) {
        List<Sample> sorted = new ArrayList<>(samples);
        Comparator<Sample> comparator = Comparator
                .comparingInt(Sample::featureCount)
                .thenComparing(Sample::id);
        sorted.sort(comparator);
        return sorted;
    }
}