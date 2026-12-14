package pl.put.poznan.sortingmadness.rest;

import pl.put.poznan.sortingmadness.rest.dto.SortRequest;

import java.util.Map;

/**
 * Sprawdza dodatkowe reguły API. Poprawność danych i wybór algorytmów
 * są sprawdzane przez serwis w pakiecie {@code logic}.
 */
public final class SortRequestValidator {

    private SortRequestValidator() {
    }

    /**
     * Sprawdza obecność żądania, limit algorytmów i brak pustych tekstów.
     *
     * @param request żądanie sortowania
     * @throws InvalidSortRequestException gdy żądanie narusza reguły API
     */
    public static void validate(SortRequest request) {
        if (request == null) {
            throw new InvalidSortRequestException("Request must not be null");
        }
        if (request.getAlgorithms() != null && request.getAlgorithms().size() > 6) {
            throw new InvalidSortRequestException("Select between 1 and 6 algorithms");
        }
        if (request.getData() == null) {
            return;
        }
        for (Object element : request.getData()) {
            Object value = request.getProperty() == null ? element
                    : element instanceof Map ? ((Map<?, ?>) element).get(request.getProperty()) : null;
            if (value instanceof String && ((String) value).isBlank()) {
                throw new InvalidSortRequestException("Text values must not be blank");
            }
        }
    }
}
