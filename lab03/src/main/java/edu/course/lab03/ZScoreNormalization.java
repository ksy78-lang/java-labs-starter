package edu.course.lab03;

public class ZScoreNormalization implements NormalizationStrategy {
    @Override
    public double[] normalize(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Массив не может быть пустым");
        }

        
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        double mean = sum / values.length;

       
        double varianceSum = 0;
        for (double v : values) {
            varianceSum += Math.pow(v - mean, 2);
        }
        double stdDev = Math.sqrt(varianceSum / values.length);

        
        double[] normalized = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            normalized[i] = (stdDev == 0) ? 0.0 : (values[i] - mean) / stdDev;
        }
        return normalized;
    }
}