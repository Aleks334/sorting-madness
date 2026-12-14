package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sortingmadness.logic.data.DataValueComparator;
import pl.put.poznan.sortingmadness.logic.SortResult;
import pl.put.poznan.sortingmadness.logic.algorithm.SortingAlgorithmRegistry;
import pl.put.poznan.sortingmadness.logic.SortingService;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;
import pl.put.poznan.sortingmadness.rest.dto.SortResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortControllerTest {

    private final StubSortingService service = new StubSortingService();
    private final SortController controller = new SortController(service);

    @Test
    void rejectsEmptyDataWithoutCallingSortingService() {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> controller.sort(new SortRequest(List.of(), List.of("bubble"))));

        assertEquals("Data must not be empty", exception.getMessage());
        assertEquals(0, service.calls);
    }

    @Test
    void rejectsUnsupportedAlgorithmWithoutCallingSortingService() {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> controller.sort(new SortRequest(List.of(1), List.of("unknown"))));

        assertEquals("Algorithm names must be: bubble, insertion, selection, merge, quick, heap",
                exception.getMessage());
        assertEquals(0, service.calls);
    }

    @Test
    void rejectsMixedDataWithoutCallingSortingService() {
        assertThrows(InvalidSortRequestException.class,
                () -> controller.sort(new SortRequest(List.of(1, "a"), List.of("quick"))));

        assertEquals(0, service.calls);
    }

    @Test
    void delegatesRequestedAlgorithmsAndDataWithExistingComparator() {
        List<Object> data = List.of(3, -1, 2.5);
        List<String> algorithms = List.of("quick", "bubble");
        service.results = List.of(
                new SortResult<>("quick", List.of(-1, 2.5, 3), 125_000),
                new SortResult<>("bubble", List.of(-1, 2.5, 3), 42_000));

        SortResponse response = controller.sort(new SortRequest(data, algorithms));

        assertEquals(1, service.calls);
        assertSame(data, service.data);
        assertSame(algorithms, service.algorithms);
        assertSame(DataValueComparator.INSTANCE, service.comparator);
        assertEquals(List.of(-1, 2.5, 3), response.getData());
        assertEquals(2, response.getTimings().size());
        assertEquals("quick", response.getTimings().get(0).getAlgorithm());
        assertEquals(0.125, response.getTimings().get(0).getTimeMs());
        assertEquals("bubble", response.getTimings().get(1).getAlgorithm());
        assertEquals(0.042, response.getTimings().get(1).getTimeMs());
    }

    @Test
    void returnsOneTextDataSetAndTimingsForAllRequestedAlgorithms() {
        List<String> algorithms = List.of("bubble", "insertion", "selection", "merge", "quick", "heap");
        List<SortResult<Object>> results = new ArrayList<>();
        for (String algorithm : algorithms) {
            results.add(new SortResult<>(algorithm, List.of("ala", "dom", "kot"), 500_000));
        }
        service.results = results;

        SortResponse response = controller.sort(
                new SortRequest(List.of("kot", "ala", "dom"), algorithms));

        assertEquals(List.of("ala", "dom", "kot"), response.getData());
        assertEquals(algorithms.size(), response.getTimings().size());
        for (int i = 0; i < algorithms.size(); i++) {
            assertEquals(algorithms.get(i), response.getTimings().get(i).getAlgorithm());
            assertEquals(0.5, response.getTimings().get(i).getTimeMs());
        }
    }

    private static class StubSortingService extends SortingService {
        private List<SortResult<Object>> results;
        private List<String> algorithms;
        private List<?> data;
        private Comparator<?> comparator;
        private int calls;

        private StubSortingService() {
            super(new SortingAlgorithmRegistry(List.of()));
        }

        @Override
        public <T> List<SortResult<T>> sort(
                List<String> algorithmNames, List<T> input, Comparator<? super T> ordering) {
            calls++;
            algorithms = algorithmNames;
            data = input;
            comparator = ordering;
            List<SortResult<T>> typedResults = new ArrayList<>();
            for (SortResult<Object> result : results) {
                @SuppressWarnings("unchecked")
                List<T> sorted = (List<T>) result.getSortedData();
                typedResults.add(new SortResult<>(result.getAlgorithmName(), sorted, result.getExecutionTimeNanos()));
            }
            return typedResults;
        }
    }
}
