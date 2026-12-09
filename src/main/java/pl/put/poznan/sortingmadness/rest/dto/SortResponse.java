package pl.put.poznan.sortingmadness.rest.dto;

import java.util.List;

public class SortResponse {

    private List<Object> data;
    private List<AlgorithmTiming> timings;

    public SortResponse() {
    }

    public SortResponse(List<Object> data, List<AlgorithmTiming> timings) {
        this.data = data;
        this.timings = timings;
    }

    public List<Object> getData() {
        return data;
    }

    public void setData(List<Object> data) {
        this.data = data;
    }

    public List<AlgorithmTiming> getTimings() {
        return timings;
    }

    public void setTimings(List<AlgorithmTiming> timings) {
        this.timings = timings;
    }
}
