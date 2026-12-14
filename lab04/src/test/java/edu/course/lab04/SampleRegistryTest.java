package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;

public class SampleRegistryTest {

    @Test
    public void testLogicalEqualityFindsSameValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId key1 = new SampleId("Iris", 1);
        SampleId key2 = new SampleId("Iris", 1); 
        DataSample sample = new DataSample(new double[]{5.1, 3.5});
        
        registry.put(key1, sample);
        
        assertTrue(registry.contains(key2));
        assertEquals(sample, registry.get(key2));
    }

    @Test
    public void testPutWithEqualKeyReplacesValue() {
        SampleRegistry registry = new SampleRegistry();
        SampleId key1 = new SampleId("Iris", 1);
        SampleId key2 = new SampleId("Iris", 1);
        
        DataSample sample1 = new DataSample(new double[]{1.0});
        DataSample sample2 = new DataSample(new double[]{2.0});
        
        registry.put(key1, sample1);
        registry.put(key2, sample2);
        
        assertEquals(1, registry.size());
        assertEquals(sample2, registry.get(key1));
    }

    @Test
    public void testHashCollisionSavesDifferentValues() {
        SampleRegistry registry = new SampleRegistry();
        // В Java строки "FB" и "Ea" выдают одинаковый hashCode (2236)
        SampleId key1 = new SampleId("FB", 1);
        SampleId key2 = new SampleId("Ea", 1);
        
        assertEquals(key1.hashCode(), key2.hashCode());
        assertNotEquals(key1, key2);
        
        DataSample sample1 = new DataSample(new double[]{1.1});
        DataSample sample2 = new DataSample(new double[]{2.2});
        
        registry.put(key1, sample1);
        registry.put(key2, sample2);
        
        assertEquals(2, registry.size());
        assertEquals(sample1, registry.get(key1));
        assertEquals(sample2, registry.get(key2));
    }

    @Test
    public void testEqualsWithNullAndDifferentType() {
        SampleId key = new SampleId("Iris", 1);
        
        assertNotEquals(null, key);
        assertNotEquals("Просто строка", key);
    }

    class MutableSampleId {
        String datasetName;
        int id;

        MutableSampleId(String datasetName, int id) {
            this.datasetName = datasetName;
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            MutableSampleId that = (MutableSampleId) o;
            return id == that.id && datasetName.equals(that.datasetName);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(datasetName, id);
        }
    }

    @Test
    public void testMutableKeyProblem() {
        HashMap<MutableSampleId, DataSample> map = new HashMap<>();
        MutableSampleId badKey = new MutableSampleId("Titanic", 10);
        
        map.put(badKey, new DataSample(new double[]{0.5}));
        
        badKey.id = 99;
    
        assertNull(map.get(badKey));
    }
}
