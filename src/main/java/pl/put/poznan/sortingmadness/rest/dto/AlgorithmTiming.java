package pl.put.poznan.sortingmadness.rest.dto;

public class AlgorithmTiming {

    private String algorithm;
    private double timeMs;

    public AlgorithmTiming() {
    }

    public AlgorithmTiming(String algorithm, double timeMs) {
        this.algorithm = algorithm;
        this.timeMs = timeMs;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public double getTimeMs() {
        return timeMs;
    }

    public void setTimeMs(double timeMs) {
        this.timeMs = timeMs;
    }
}
