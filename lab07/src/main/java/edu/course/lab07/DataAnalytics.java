package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {
    public static List<Observation> filterByStatus(
        List<Observation> photos, String wantedStatus) {
    return photos.stream()
            .filter(photo -> photo.status().equals(wantedStatus))
            .toList();
}
public static List<String> normalizedLabels(List<Observation> photos) {
    return photos.stream()
            .map(photo -> photo.label())
            .map(label -> label.strip().toLowerCase(Locale.ROOT))
            .sorted()
            .toList();
}


public static Map<String, Long> countBySource(List<Observation> photos) {
    return photos.stream()
            .collect(Collectors.groupingBy(
                    photo -> photo.source(),
                    Collectors.counting()
            ));
}



public static Optional<Observation> maxByFeatureCount(List<Observation> photos) {
    return photos.stream()
            .max(Comparator.comparingInt(photo -> photo.featureCount()));
}

public static List<Observation> sortByFeatureCountAndLabel(List<Observation> photos) {
    var order = Comparator.comparingInt(Observation::featureCount)
            .thenComparing(photo -> photo.label());

    return photos.stream()
            .sorted(order)
            .toList();
}

    public static Map<String, Double> averageFeatureCountBySource(List<Observation> photos) {
        return photos.stream()
                .collect(Collectors.groupingBy(
                        photo -> photo.source(),
                        Collectors.averagingInt(photo -> photo.featureCount())
                ));
    }
}
