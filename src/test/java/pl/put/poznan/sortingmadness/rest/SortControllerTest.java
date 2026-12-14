package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sortingmadness.logic.data.InvalidObjectDataException;
import pl.put.poznan.sortingmadness.logic.SortResult;
import pl.put.poznan.sortingmadness.logic.algorithm.SortingAlgorithmRegistry;
import pl.put.poznan.sortingmadness.logic.SortingService;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;
import pl.put.poznan.sortingmadness.rest.dto.SortResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    void delegatesNumericDataToSortValues() {
        List<Object> data = List.of(3, -1, 2.5);
        List<String> algorithms = List.of("quick", "bubble");
        service.results = List.of(
                new SortResult<>("quick", List.of(-1, 2.5, 3), 125_000),
                new SortResult<>("bubble", List.of(-1, 2.5, 3), 42_000));

        SortResponse response = controller.sort(new SortRequest(data, algorithms));

        assertEquals(1, service.calls);
        assertSame(data, service.data);
        assertSame(algorithms, service.algorithms);
        assertEquals(1, service.valueCalls);
        assertEquals(0, service.objectCalls);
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

    @Test
    void delegatesObjectsAndPropertyToSortObjectsAndPreservesCompleteObjects() {
        List<Object> input = List.of(Map.of("age", 30, "name", "Jan"), Map.of("age", 20.5, "name", "Ala"));
        List<Object> sorted = List.of(input.get(1), input.get(0));
        List<String> algorithms = List.of("heap", "quick");
        service.results = List.of(new SortResult<>("heap", sorted, 250_000),
                new SortResult<>("quick", sorted, 100_000));

        SortResponse response = controller.sort(new SortRequest(input, algorithms, "age"));

        assertEquals(1, service.calls);
        assertEquals(0, service.valueCalls);
        assertEquals(1, service.objectCalls);
        assertSame(input, service.data);
        assertSame(algorithms, service.algorithms);
        assertEquals("age", service.property);
        assertEquals(sorted, response.getData());
        assertSame(input.get(1), response.getData().get(0));
        assertEquals("heap", response.getTimings().get(0).getAlgorithm());
        assertEquals(0.25, response.getTimings().get(0).getTimeMs());
        assertEquals("quick", response.getTimings().get(1).getAlgorithm());
        assertEquals(0.1, response.getTimings().get(1).getTimeMs());
    }

    @Test
    void supportsTextPropertyWithoutDiscardingOtherFields() {
        List<Object> input = List.of(Map.of("name", "Jan", "id", 1), Map.of("name", "Ala", "id", 2));
        service.results = List.of(new SortResult<>("merge", List.of(input.get(1), input.get(0)), 1_000));

        SortResponse response = controller.sort(new SortRequest(input, List.of("merge"), "name"));

        assertEquals("name", service.property);
        assertEquals(1, service.objectCalls);
        assertEquals(List.of(input.get(1), input.get(0)), response.getData());
    }

    @Test
    void rejectsObjectsWithoutPropertyBeforeCallingService() {
        assertThrows(InvalidObjectDataException.class,
                () -> controller.sort(new SortRequest(List.of(Map.of("age", 20)), List.of("quick"))));

        assertEquals(0, service.calls);
    }

    @Test
    void rejectsMissingObjectKeyBeforeCallingService() {
        assertThrows(InvalidObjectDataException.class,
                () -> controller.sort(new SortRequest(List.of(Map.of("name", "Ala")), List.of("quick"), "age")));

        assertEquals(0, service.calls);
    }

    private static class StubSortingService extends SortingService {
        private List<SortResult<Object>> results;
        private List<String> algorithms;
        private List<?> data;
        private String property;
        private int valueCalls;
        private int objectCalls;
        private int calls;

        private StubSortingService() {
            super(new SortingAlgorithmRegistry(List.of()));
        }

        @Override
        public <T> List<SortResult<T>> sortValues(List<String> algorithmNames, List<T> input) {
            calls++;
            algorithms = algorithmNames;
            data = input;
            valueCalls++;
            List<SortResult<T>> typedResults = new ArrayList<>();
            for (SortResult<Object> result : results) {
                @SuppressWarnings("unchecked")
                List<T> sorted = (List<T>) result.getSortedData();
                typedResults.add(new SortResult<>(result.getAlgorithmName(), sorted, result.getExecutionTimeNanos()));
            }
            return typedResults;
        }

        @Override
        public List<SortResult<Object>> sortObjects(
                List<String> algorithmNames, List<?> input, String sortProperty) {
            calls++;
            objectCalls++;
            algorithms = algorithmNames;
            data = input;
            property = sortProperty;
            return results;
        }
    }
}
