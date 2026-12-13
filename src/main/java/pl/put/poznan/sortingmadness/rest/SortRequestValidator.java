package pl.put.poznan.sortingmadness.rest;

import pl.put.poznan.sortingmadness.rest.dto.SortRequest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SortRequestValidator {

    private static final List<String> ALGORITHM_NAMES = List.of(
            "bubble", "insertion", "selection", "merge", "quick", "heap");

    private SortRequestValidator() {
    }

    public static void validate(SortRequest request) {
        if (request == null || request.getData() == null || request.getData().isEmpty()) {
            throw new InvalidSortRequestException("Data must not be empty");
        }

        List<Object> data = request.getData();
        boolean numbersOnly = data.stream().allMatch(SortRequestValidator::isFiniteNumber);
        boolean stringsOnly = data.stream().allMatch(value -> value instanceof String);
        if (!numbersOnly && !stringsOnly) {
            throw new InvalidSortRequestException(
                    "Data must contain only finite numbers or only strings, without nulls or mixed types");
        }
        if (stringsOnly && data.stream().anyMatch(value -> ((String) value).isBlank())) {
            throw new InvalidSortRequestException("Text values must not be blank");
        }

        List<String> algorithms = request.getAlgorithms();
        if (algorithms == null || algorithms.isEmpty() || algorithms.size() > ALGORITHM_NAMES.size()) {
            throw new InvalidSortRequestException(
                    "Select between 1 and " + ALGORITHM_NAMES.size() + " algorithms");
        }

        Set<String> selected = new HashSet<>();
        for (String algorithm : algorithms) {
            if (algorithm == null || !ALGORITHM_NAMES.contains(algorithm)) {
                throw new InvalidSortRequestException(
                        "Algorithm names must be: " + String.join(", ", ALGORITHM_NAMES));
            }
            if (!selected.add(algorithm)) {
                throw new InvalidSortRequestException("Algorithm names must be unique");
            }
        }
    }

    private static boolean isFiniteNumber(Object value) {
        if (!(value instanceof Number)) {
            return false;
        }
        if (value instanceof Double || value instanceof Float) {
            return Double.isFinite(((Number) value).doubleValue());
        }
        return true;
    }
}
