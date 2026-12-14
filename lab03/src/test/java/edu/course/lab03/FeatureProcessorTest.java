package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FeatureProcessorTest {

    @Test
    public void testMinMaxNormalization() {
        NormalizationStrategy strategy = new MinMaxNormalization();
        double[] input = {0.0, 5.0, 10.0};
        double[] expected = {0.0, 0.5, 1.0};
        assertArrayEquals(expected, strategy.normalize(input), 0.001);
    }

    @Test
    public void testMinMaxSameValues() {
        NormalizationStrategy strategy = new MinMaxNormalization();
        double[] input = {5.0, 5.0, 5.0};
        double[] expected = {0.0, 0.0, 0.0};
        assertArrayEquals(expected, strategy.normalize(input), 0.001);
    }

    @Test
    public void testMeanCenteringNormalization() {
        NormalizationStrategy strategy = new MeanCenteringNormalization();
        double[] input = {2.0, 4.0, 6.0}; 
        double[] expected = {-2.0, 0.0, 2.0};
        assertArrayEquals(expected, strategy.normalize(input), 0.001);
    }

    @Test
    public void testMeanCenteringEmptyOrNull() {
        NormalizationStrategy strategy = new MeanCenteringNormalization();
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(new double[]{}));
        assertThrows(IllegalArgumentException.class, () -> strategy.normalize(null));
    }

    @Test
    public void testZScoreNormalization() {
        NormalizationStrategy strategy = new ZScoreNormalization();
        double[] input = {1.0, 2.0, 3.0}; 
        double[] expected = {-1.2247, 0.0, 1.2247};
        assertArrayEquals(expected, strategy.normalize(input), 0.001);
    }

    @Test
    public void testZScoreSameValues() {
        NormalizationStrategy strategy = new ZScoreNormalization();
        double[] input = {3.0, 3.0, 3.0};
        double[] expected = {0.0, 0.0, 0.0};
        assertArrayEquals(expected, strategy.normalize(input), 0.001);
    }

    @Test
    public void testArrayImmutability() {
       
        NormalizationStrategy strategy = new MinMaxNormalization();
        double[] original = {1.0, 5.0, 10.0};
        double[] originalCopy = original.clone();
        
        strategy.normalize(original);
        
        assertArrayEquals(originalCopy, original, "Ошибка: исходный массив был изменен!");
    }

    @Test
    public void testPolymorphismInFeatureProcessor() {
        
        double[] input = {0.0, 10.0};
        FeatureProcessor processorMinMax = new FeatureProcessor(new MinMaxNormalization());
        assertArrayEquals(new double[]{0.0, 1.0}, processorMinMax.process(input), 0.001);
        
        FeatureProcessor processorMean = new FeatureProcessor(new MeanCenteringNormalization());
        assertArrayEquals(new double[]{-5.0, 5.0}, processorMean.process(input), 0.001);
    }
}