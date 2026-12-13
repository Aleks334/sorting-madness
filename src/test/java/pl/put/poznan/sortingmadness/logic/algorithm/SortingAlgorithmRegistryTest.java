package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SortingAlgorithmRegistryTest {

    private static class StubAlgorithm implements SortingAlgorithm {
        private final String name;

        StubAlgorithm(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public <T> void sort(List<T> data, Comparator<? super T> comparator) {
            data.sort(comparator);
        }
    }

    private final SortingAlgorithm bubble = new StubAlgorithm("bubble");
    private final SortingAlgorithm quick = new StubAlgorithm("quick");

    @Test
    void returnsAlgorithmSelectedByName() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble, quick));

        assertSame(bubble, registry.get("bubble"));
        assertSame(quick, registry.get("quick"));
    }

    @Test
    void selectedAlgorithmSortsData() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble));
        List<Integer> data = new ArrayList<>(List.of(3, 1, 2));

        registry.get("bubble").sort(data, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3), data);
    }

    @Test
    void throwsForUnknownName() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble));

        UnknownAlgorithmException exception =
                assertThrows(UnknownAlgorithmException.class, () -> registry.get("bogosort"));
        assertEquals("Unknown sorting algorithm: bogosort", exception.getMessage());
        assertFalse(registry.contains("bogosort"));
    }

    @Test
    void throwsForNullName() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble));

        assertThrows(UnknownAlgorithmException.class, () -> registry.get(null));
        assertFalse(registry.contains(null));
    }

    @Test
    void namesAreCaseSensitive() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(bubble));

        assertTrue(registry.contains("bubble"));
        assertThrows(UnknownAlgorithmException.class, () -> registry.get("Bubble"));
    }

    @Test
    void rejectsDuplicateNames() {
        List<SortingAlgorithm> algorithms = List.of(bubble, new StubAlgorithm("bubble"));

        assertThrows(IllegalStateException.class, () -> new SortingAlgorithmRegistry(algorithms));
    }

    @Test
    void rejectsBlankName() {
        List<SortingAlgorithm> algorithms = List.of(new StubAlgorithm(" "));

        assertThrows(IllegalStateException.class, () -> new SortingAlgorithmRegistry(algorithms));
    }

    @Test
    void worksWithoutAlgorithms() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of());

        assertTrue(registry.getAvailableNames().isEmpty());
        assertThrows(UnknownAlgorithmException.class, () -> registry.get("bubble"));
    }

    @Test
    void listsAvailableNamesSorted() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(quick, bubble));
        
        assertEquals(List.of("bubble", "quick"), new ArrayList<>(registry.getAvailableNames()));  
    }

    @Test
    void cannotAddNewSortingAlgorithmNamesToRegistryInRuntime() {
        SortingAlgorithmRegistry registry = new SortingAlgorithmRegistry(List.of(quick, bubble));

        Set<String> names = registry.getAvailableNames();
        assertThrows(UnsupportedOperationException.class, () -> names.add("heap"));
    }
}
