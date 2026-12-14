package edu.course.lab04;

public class DataSample {
    private final double[] features;

    public DataSample(double[] features) {
        this.features = features.clone();  
    }

    public double[] getFeatures() {
        return features.clone();
    }
}