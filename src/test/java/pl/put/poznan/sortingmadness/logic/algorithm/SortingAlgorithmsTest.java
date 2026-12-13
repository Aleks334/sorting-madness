package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import pl.put.poznan.sortingmadness.logic.data.DataValueComparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SortingAlgorithmsTest {

    static Stream<SortingAlgorithm> allAlgorithms() {
        return Stream.of(
                new BubbleSort(),
                new InsertionSort(),
                new SelectionSort(),
                new MergeSort(),
                new QuickSort(),
                new HeapSort()
        );
    }

    static Stream<SortingAlgorithm> stableAlgorithms() {
        return Stream.of(
                new BubbleSort(),
                new InsertionSort(),
                new MergeSort()
        );
    }

    @Test
    void algorithmsExposeExpectedUniqueNamesInRegistry() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(
                new BubbleSort(),
                new InsertionSort(),
                new SelectionSort(),
                new MergeSort(),
                new QuickSort(),
                new HeapSort()
        ));

        assertEquals(
                Set.of("bubble", "insertion", "selection", "merge", "quick", "heap"),
                registry.getAvailableNames()
        );
    }

    @ParameterizedTest(name = "{0}: empty list")
    @MethodSource("allAlgorithms")
    void sortsEmptyList(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>();

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(), data);
    }

    @ParameterizedTest(name = "{0}: single element")
    @MethodSource("allAlgorithms")
    void sortsSingleElementList(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(42));

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(42), data);
    }

    @ParameterizedTest(name = "{0}: already sorted")
    @MethodSource("allAlgorithms")
    void sortsAlreadySortedIntegers(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(1, 2, 3, 4, 5));

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5), data);
    }

    @ParameterizedTest(name = "{0}: reverse sorted")
    @MethodSource("allAlgorithms")
    void sortsReverseSortedIntegers(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(5, 4, 3, 2, 1));

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5), data);
    }

    @ParameterizedTest(name = "{0}: unsorted with negatives and duplicates")
    @MethodSource("allAlgorithms")
    void sortsUnsortedIntegersWithNegativesAndDuplicates(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(3, -1, 4, 1, 5, -9, 2, 6, 5, 3, 0, -1));

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(-9, -1, -1, 0, 1, 2, 3, 3, 4, 5, 5, 6), data);
    }

    @ParameterizedTest(name = "{0}: all equal elements")
    @MethodSource("allAlgorithms")
    void sortsAllEqualElements(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(7, 7, 7, 7, 7));

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(List.of(7, 7, 7, 7, 7), data);
    }

    @ParameterizedTest(name = "{0}: mixed numeric types with DataValueComparator")
    @MethodSource("allAlgorithms")
    void sortsMixedNumbersUsingDataValueComparator(SortingAlgorithm algorithm) {
        List<Object> data = new ArrayList<>(List.of(
                3, 1.5, -2, 2.0, 1000000000000000001L, 1000000000000000000L, 0
        ));

        algorithm.sort(data, DataValueComparator.INSTANCE);

        assertEquals(
                List.of(-2, 0, 1.5, 2.0, 3, 1000000000000000000L, 1000000000000000001L),
                data
        );
    }

    @ParameterizedTest(name = "{0}: strings lexicographically with DataValueComparator")
    @MethodSource("allAlgorithms")
    void sortsStringsLexicographicallyUsingDataValueComparator(SortingAlgorithm algorithm) {
        List<Object> data = new ArrayList<>(List.of("kot", "ala", "dom", "Ala", "bąk", ""));

        algorithm.sort(data, DataValueComparator.INSTANCE);

        assertEquals(List.of("", "Ala", "ala", "bąk", "dom", "kot"), data);
    }

    @ParameterizedTest(name = "{0}: custom reverse comparator")
    @MethodSource("allAlgorithms")
    void sortsWithCustomReverseComparator(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(2, 5, 1, 4, 3));

        algorithm.sort(data, Comparator.reverseOrder());

        assertEquals(List.of(5, 4, 3, 2, 1), data);
    }

    @ParameterizedTest(name = "{0}: larger seeded random dataset")
    @MethodSource("allAlgorithms")
    void sortsLargerRandomDataset(SortingAlgorithm algorithm) {
        Random random = new Random(42);
        List<Integer> data = new ArrayList<>(200);
        for (int i = 0; i < 200; i++) {
            data.add(random.nextInt(100) - 50);
        }
        List<Integer> expected = new ArrayList<>(data);
        Collections.sort(expected);

        algorithm.sort(data, Comparator.naturalOrder());

        assertEquals(expected, data);
    }

    @ParameterizedTest(name = "{0}: rejects null data")
    @MethodSource("allAlgorithms")
    void throwsOnNullData(SortingAlgorithm algorithm) {
        assertThrows(NullPointerException.class, () -> algorithm.sort(null, Comparator.naturalOrder()));
    }

    @ParameterizedTest(name = "{0}: rejects null comparator")
    @MethodSource("allAlgorithms")
    void throwsOnNullComparator(SortingAlgorithm algorithm) {
        List<Integer> data = new ArrayList<>(List.of(3, 1, 2));

        assertThrows(NullPointerException.class, () -> algorithm.sort(data, null));
    }

    @ParameterizedTest(name = "{0}: stateless across repeated calls")
    @MethodSource("allAlgorithms")
    void supportsRepeatedCallsWithoutSharedState(SortingAlgorithm algorithm) {
        List<Integer> first = new ArrayList<>(List.of(9, 3, 7));
        List<String> second = new ArrayList<>(List.of("c", "a", "b"));

        algorithm.sort(first, Comparator.naturalOrder());
        algorithm.sort(second, Comparator.naturalOrder());

        assertEquals(List.of(3, 7, 9), first);
        assertEquals(List.of("a", "b", "c"), second);
    }

    @ParameterizedTest(name = "{0}: preserves relative order of equal keys")
    @MethodSource("stableAlgorithms")
    void preservesOrderOfEqualElementsForStableAlgorithms(SortingAlgorithm algorithm) {
        List<KeyedItem> data = new ArrayList<>(List.of(
                new KeyedItem(2, "first-2"),
                new KeyedItem(1, "first-1"),
                new KeyedItem(2, "second-2"),
                new KeyedItem(1, "second-1"),
                new KeyedItem(2, "third-2")
        ));

        algorithm.sort(data, Comparator.comparingInt(item -> item.key));

        assertEquals(
                List.of("first-1", "second-1", "first-2", "second-2", "third-2"),
                List.of(
                        data.get(0).label,
                        data.get(1).label,
                        data.get(2).label,
                        data.get(3).label,
                        data.get(4).label
                )
        );
    }

    private static final class KeyedItem {
        final int key;
        final String label;

        KeyedItem(int key, String label) {
            this.key = key;
            this.label = label;
        }
    }
}
