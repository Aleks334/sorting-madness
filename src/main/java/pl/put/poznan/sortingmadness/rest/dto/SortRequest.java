package pl.put.poznan.sortingmadness.rest.dto;

import java.util.List;

public class SortRequest {

    private List<Object> data;
    private List<String> algorithms;

    public SortRequest() {
    }

    public SortRequest(List<Object> data, List<String> algorithms) {
        this.data = data;
        this.algorithms = algorithms;
    }

    public List<Object> getData() {
        return data;
    }

    public void setData(List<Object> data) {
        this.data = data;
    }

    public List<String> getAlgorithms() {
        return algorithms;
    }

    public void setAlgorithms(List<String> algorithms) {
        this.algorithms = algorithms;
    }
}
