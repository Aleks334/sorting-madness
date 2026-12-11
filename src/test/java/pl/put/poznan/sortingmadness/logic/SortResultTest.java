package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class SortResultTest {

    @Test
    void exposesAlgorithmNameDataAndNanos() {
        SortResult<Integer> result = new SortResult<>("quick", List.of(1, 2, 3), 1_234L);

        assertEquals("quick", result.getAlgorithmName());
        assertEquals(List.of(1, 2, 3), result.getSortedData());
        assertEquals(1_234L, result.getExecutionTimeNanos());
    }

    @Test
    void convertsNanosToFractionalMillis() {
        SortResult<Integer> result = new SortResult<>("quick", List.of(), 2_500_000L);

        assertEquals(2.5, result.getExecutionTimeMillis());
    }

    @Test
    void subMillisecondTimeIsNotRoundedToZero() {
        SortResult<Integer> result = new SortResult<>("quick", List.of(), 1_500L);

        assertEquals(0.0015, result.getExecutionTimeMillis(), 1e-12);
    }

    @Test
    void sortedDataIsUnmodifiable() {
        SortResult<Integer> result = new SortResult<>("quick", List.of(1, 2), 0L);

        assertThrows(UnsupportedOperationException.class, () -> result.getSortedData().add(3));
    }

    @Test
    void sortedDataIsCopiedFromInput() {
        List<Integer> data = new ArrayList<>(List.of(1, 2));
        SortResult<Integer> result = new SortResult<>("quick", data, 0L);

        data.add(3);

        assertEquals(List.of(1, 2), result.getSortedData());
    }

    @Test
    void rejectsNegativeTime() {
        assertThrows(IllegalArgumentException.class, () -> new SortResult<>("quick", List.of(), -1L));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new SortResult<>(null, List.of(), 0L));
        assertThrows(NullPointerException.class, () -> new SortResult<Integer>("quick", null, 0L));
    }
}
