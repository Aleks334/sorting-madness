package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortControllerTest {

    private final SortController controller = new SortController();

    @Test
    void rejectsEmptyDataBeforeReachingPendingSortingIntegration() {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> controller.sort(new SortRequest(List.of(), List.of("bubble"))));

        assertEquals("Data must not be empty", exception.getMessage());
    }

    @Test
    void rejectsUnsupportedAlgorithmBeforeReachingPendingSortingIntegration() {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> controller.sort(new SortRequest(List.of(1), List.of("unknown"))));

        assertEquals("Algorithm names must be: bubble, insertion, selection, merge, quick or heap",
                exception.getMessage());
    }

    @Test
    void reportsPendingIntegrationForValidNumericRequest() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.sort(new SortRequest(List.of(3, 1, 2), List.of("bubble"))));

        assertEquals(HttpStatus.NOT_IMPLEMENTED, exception.getStatus());
        assertEquals("Sorting service is not integrated yet", exception.getReason());
    }

    @Test
    void reportsPendingIntegrationForValidTextRequestWithAllAlgorithms() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.sort(new SortRequest(List.of("kot", "ala"),
                        List.of("bubble", "insertion", "selection", "merge", "quick", "heap"))));

        assertEquals(HttpStatus.NOT_IMPLEMENTED, exception.getStatus());
    }
}
