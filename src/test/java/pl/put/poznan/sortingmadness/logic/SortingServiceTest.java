package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SortingServiceTest {

    /** Algorytm zapamiętujący otrzymaną listę i jej zawartość przed sortowaniem. */
    private static class RecordingAlgorithm implements SortingAlgorithm {
        private final String name;
        private final List<List<?>> receivedLists = new ArrayList<>();
        private final List<List<?>> receivedContents = new ArrayList<>();

        RecordingAlgorithm(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public <T> void sort(List<T> data, Comparator<? super T> comparator) {
            receivedLists.add(data);
            receivedContents.add(new ArrayList<>(data));
            data.sort(comparator);
        }
    }

    private static LongSupplier fakeClock(long... ticks) {
        Iterator<Long> iterator = Arrays.stream(ticks).iterator();
        return iterator::next;
    }

    private final RecordingAlgorithm bubble = new RecordingAlgorithm("bubble");
    private final RecordingAlgorithm quick = new RecordingAlgorithm("quick");
    private final SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble, quick));

    @Test
    void measuresExecutionTimeOfEachAlgorithm() {
        SortingService service = new SortingService(registry, fakeClock(0L, 2_500_000L, 10_000_000L, 10_750_000L));

        List<SortResult<Integer>> results =
                service.sort(List.of("bubble", "quick"), List.of(3, 1, 2), Comparator.naturalOrder());

        assertEquals(2.5, results.get(0).getExecutionTimeMillis());
        assertEquals(0.75, results.get(1).getExecutionTimeMillis());
    }

    @Test
    void returnsSortedDataInOrderOfRequestedNames() {
        SortingService service = new SortingService(registry);

        List<SortResult<Integer>> results =
                service.sort(List.of("quick", "bubble"), List.of(3, 1, 2), Comparator.naturalOrder());

        assertEquals(2, results.size());
        assertEquals("quick", results.get(0).getAlgorithmName());
        assertEquals("bubble", results.get(1).getAlgorithmName());
        for (SortResult<Integer> result : results) {
            assertEquals(List.of(1, 2, 3), result.getSortedData());
        }
    }

    @Test
    void eachAlgorithmGetsIndependentUnsortedCopy() {
        SortingService service = new SortingService(registry);
        List<Integer> input = new ArrayList<>(List.of(3, 1, 2));

        service.sort(List.of("bubble", "quick"), input, Comparator.naturalOrder());

        assertEquals(List.of(3, 1, 2), bubble.receivedContents.get(0));
        assertEquals(List.of(3, 1, 2), quick.receivedContents.get(0));
        assertNotSame(input, bubble.receivedLists.get(0));
        assertNotSame(input, quick.receivedLists.get(0));
        assertNotSame(bubble.receivedLists.get(0), quick.receivedLists.get(0));
    }

    @Test
    void doesNotModifyInput() {
        SortingService service = new SortingService(registry);
        List<Integer> input = new ArrayList<>(List.of(3, 1, 2));

        service.sort(List.of("bubble"), input, Comparator.naturalOrder());

        assertEquals(List.of(3, 1, 2), input);
    }

    @Test
    void duplicateNameFailsBeforeAnyAlgorithmRuns() {
        SortingService service = new SortingService(registry);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.sort(List.of("bubble", "quick", "bubble"), List.of(2, 1), Comparator.naturalOrder()));

        assertEquals("Duplicate sorting algorithm name: bubble", exception.getMessage());
        assertTrue(bubble.receivedLists.isEmpty());
        assertTrue(quick.receivedLists.isEmpty());
    }

    @Test
    void unknownNameFailsBeforeAnyAlgorithmRuns() {
        SortingService service = new SortingService(registry);

        assertThrows(UnknownAlgorithmException.class,
                () -> service.sort(List.of("bubble", "bogosort", "quick"), List.of(2, 1), Comparator.naturalOrder()));

        assertTrue(bubble.receivedLists.isEmpty());
        assertTrue(quick.receivedLists.isEmpty());
    }

    @Test
    void rejectsEmptyOrNullAlgorithmNames() {
        SortingService service = new SortingService(registry);

        assertThrows(IllegalArgumentException.class,
                () -> service.sort(List.of(), List.of(1), Comparator.<Integer>naturalOrder()));
        assertThrows(IllegalArgumentException.class,
                () -> service.sort(null, List.of(1), Comparator.<Integer>naturalOrder()));
    }

    @Test
    void rejectsNullDataOrComparator() {
        SortingService service = new SortingService(registry);

        assertThrows(NullPointerException.class,
                () -> service.sort(List.of("bubble"), null, Comparator.<Integer>naturalOrder()));
        assertThrows(NullPointerException.class,
                () -> service.sort(List.of("bubble"), List.of(1), null));
    }

    @Test
    void handlesEmptyData() {
        SortingService service = new SortingService(registry);

        List<SortResult<Integer>> results =
                service.sort(List.of("bubble"), List.<Integer>of(), Comparator.naturalOrder());

        assertTrue(results.get(0).getSortedData().isEmpty());
    }

    @Test
    void realClockGivesNonNegativeTime() {
        SortingService service = new SortingService(registry);

        List<SortResult<Integer>> results =
                service.sort(List.of("bubble"), List.of(3, 1, 2), Comparator.naturalOrder());

        assertTrue(results.get(0).getExecutionTimeMillis() >= 0);
    }
}
