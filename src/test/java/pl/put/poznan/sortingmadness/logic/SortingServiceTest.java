package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;

import pl.put.poznan.sortingmadness.logic.algorithm.BubbleSort;
import pl.put.poznan.sortingmadness.logic.algorithm.HeapSort;
import pl.put.poznan.sortingmadness.logic.algorithm.InsertionSort;
import pl.put.poznan.sortingmadness.logic.algorithm.MergeSort;
import pl.put.poznan.sortingmadness.logic.algorithm.QuickSort;
import pl.put.poznan.sortingmadness.logic.algorithm.SelectionSort;
import pl.put.poznan.sortingmadness.logic.algorithm.SortingAlgorithm;
import pl.put.poznan.sortingmadness.logic.algorithm.SortingAlgorithmRegistry;
import pl.put.poznan.sortingmadness.logic.algorithm.UnknownAlgorithmException;
import pl.put.poznan.sortingmadness.logic.data.InvalidObjectDataException;
import pl.put.poznan.sortingmadness.logic.data.InvalidSortDataException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    // --- sortValues ---

    @Test
    void sortValuesSortsNumbersNumericallyAndTextsLexicographically() {
        SortingService service = new SortingService(registry);

        List<SortResult<Object>> numbers =
                service.sortValues(List.of("bubble"), List.<Object>of(10, 2.5, 9L, 100));
        List<SortResult<Object>> texts =
                service.sortValues(List.of("bubble"), List.<Object>of("kot", "10", "9", "ala"));

        assertEquals(List.of(2.5, 9L, 10, 100), numbers.get(0).getSortedData());
        assertEquals(List.of("10", "9", "ala", "kot"), texts.get(0).getSortedData());
    }

    @Test
    void sortValuesRunsEveryRequestedAlgorithmAndKeepsInputIntact() {
        SortingService service = new SortingService(registry);
        List<Integer> input = new ArrayList<>(List.of(3, 1, 2));

        List<SortResult<Integer>> results = service.sortValues(List.of("quick", "bubble"), input);

        assertEquals("quick", results.get(0).getAlgorithmName());
        assertEquals("bubble", results.get(1).getAlgorithmName());
        assertEquals(List.of(1, 2, 3), results.get(0).getSortedData());
        assertEquals(List.of(1, 2, 3), results.get(1).getSortedData());
        assertEquals(List.of(3, 1, 2), input);
    }

    @Test
    void sortValuesRejectsInvalidAlgorithmNames() {
        SortingService service = new SortingService(registry);

        assertThrows(IllegalArgumentException.class, () -> service.sortValues(List.of(), List.of(1)));
        assertThrows(UnknownAlgorithmException.class, () -> service.sortValues(List.of("bogosort"), List.of(1)));
    }

    @Test
    void sortValuesFailsOnInvalidDataBeforeAnyAlgorithmRuns() {
        SortingService service = new SortingService(registry);
        List<String> names = List.of("bubble", "quick");

        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, List.of()));
        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, null));
        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, List.of(1, "2")));
        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, Arrays.asList((Object) null)));
        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, List.of(true)));
        assertThrows(InvalidSortDataException.class, () -> service.sortValues(names, List.of(Double.NaN)));

        assertTrue(bubble.receivedLists.isEmpty());
        assertTrue(quick.receivedLists.isEmpty());
    }

    // --- sortObjects ---

    private static Map<String, Object> person(String name, Object age) {
        Map<String, Object> person = new LinkedHashMap<>();
        person.put("name", name);
        person.put("age", age);
        return person;
    }

    private static List<Object> valuesOf(List<Object> objects, String property) {
        List<Object> values = new ArrayList<>();
        for (Object object : objects) {
            values.add(((Map<?, ?>) object).get(property));
        }
        return values;
    }

    @Test
    void sortObjectsSortsByNumericProperty() {
        SortingService service = new SortingService(registry);
        List<Object> objects = List.of(person("a", 10), person("b", 9), person("c", 100), person("d", 2));

        List<SortResult<Object>> results = service.sortObjects(List.of("bubble", "quick"), objects, "age");

        assertEquals(2, results.size());
        for (SortResult<Object> result : results) {
            assertEquals(List.of("d", "b", "a", "c"), valuesOf(result.getSortedData(), "name"));
        }
    }

    @Test
    void sortObjectsSortsByTextPropertyLexicographically() {
        SortingService service = new SortingService(registry);
        // leksykograficznie "10" < "9", mimo że liczbowo byłoby odwrotnie
        List<Object> objects = List.of(person("kot", 1), person("10", 2), person("9", 3), person("ala", 4));

        List<SortResult<Object>> results = service.sortObjects(List.of("bubble"), objects, "name");

        assertEquals(List.of("10", "9", "ala", "kot"), valuesOf(results.get(0).getSortedData(), "name"));
    }

    @Test
    void sortObjectsReturnsOriginalObjectsAndDoesNotModifyInput() {
        SortingService service = new SortingService(registry);
        Map<String, Object> ala = person("Ala", 30);
        Map<String, Object> ola = person("Ola", 25);
        List<Object> objects = new ArrayList<>(List.of(ala, ola));

        List<SortResult<Object>> results = service.sortObjects(List.of("bubble"), objects, "age");

        assertSame(ola, results.get(0).getSortedData().get(0));
        assertSame(ala, results.get(0).getSortedData().get(1));
        assertSame(ala, objects.get(0));
        assertSame(ola, objects.get(1));
    }

    @Test
    void sortObjectsFailsOnInvalidDataBeforeAnyAlgorithmRuns() {
        SortingService service = new SortingService(registry);
        List<String> names = List.of("bubble", "quick");
        List<Object> valid = List.of(person("Ala", 30), person("Ola", 25));
        List<Object> mixed = List.of(person("Ala", 30), person("Ola", "25"));

        assertThrows(InvalidObjectDataException.class, () -> service.sortObjects(names, List.of(), "age"));
        assertThrows(InvalidObjectDataException.class, () -> service.sortObjects(names, valid, "salary"));
        assertThrows(InvalidObjectDataException.class, () -> service.sortObjects(names, valid, " "));
        assertThrows(InvalidObjectDataException.class, () -> service.sortObjects(names, mixed, "age"));

        assertTrue(bubble.receivedLists.isEmpty());
        assertTrue(quick.receivedLists.isEmpty());
    }

    @Test
    void sortObjectsRejectsInvalidAlgorithmNames() {
        SortingService service = new SortingService(registry);
        List<Object> objects = List.of(person("Ala", 30));

        assertThrows(IllegalArgumentException.class, () -> service.sortObjects(List.of(), objects, "age"));
        assertThrows(UnknownAlgorithmException.class,
                () -> service.sortObjects(List.of("bogosort"), objects, "age"));
    }

    @Test
    void sortObjectsWorksWithAllRealAlgorithms() {
        List<SortingAlgorithm> algorithms = List.of(new BubbleSort(), new InsertionSort(), new SelectionSort(),
                new MergeSort(), new QuickSort(), new HeapSort());
        SortingService service = new SortingService(new SortingAlgorithmRegistry(algorithms));
        List<String> names = algorithms.stream().map(SortingAlgorithm::getName).collect(Collectors.toList());

        Random random = new Random(42);
        List<Object> objects = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            objects.add(person("p" + i, random.nextInt(20))); // dużo powtórzeń wieku
        }
        List<Object> expectedAges = valuesOf(objects, "age");
        expectedAges.sort(null);

        List<SortResult<Object>> results = service.sortObjects(names, objects, "age");

        assertEquals(6, results.size());
        for (SortResult<Object> result : results) {
            // sprawdzamy kolejność kluczy; kolejność obiektów o równych kluczach zależy od algorytmu
            assertEquals(expectedAges, valuesOf(result.getSortedData(), "age"), result.getAlgorithmName());
            assertEquals(200, result.getSortedData().size());
            assertTrue(result.getSortedData().containsAll(objects), result.getAlgorithmName());
        }
    }
}
