package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;

public class SampleRegistry {
    private final Map<SampleId, DataSample> registry = new HashMap<>();

    public void put(SampleId id, DataSample sample) {
        registry.put(id, sample);
    }

    public DataSample get(SampleId id) {
        return registry.get(id);
    }

    public void remove(SampleId id) {
        registry.remove(id);
    }

    public boolean contains(SampleId id) {
        return registry.containsKey(id);
    }

    public int size() {
        return registry.size();
    }
}