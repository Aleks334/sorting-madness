package pl.put.poznan.sortingmadness.logic.data;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataValueComparatorTest {

    private final DataValueComparator comparator = DataValueComparator.INSTANCE;

    @Test
    void comparesIntegerWithDouble() {
        assertTrue(comparator.compare(1, 1.5) < 0);
        assertTrue(comparator.compare(2, 1.5) > 0);
    }

    @Test
    void treatsEqualValuesOfDifferentTypesAsEqual() {
        assertEquals(0, comparator.compare(2, 2.0));
        assertEquals(0, comparator.compare(2L, 2));
    }

    @Test
    void comparesNegativeNumbers() {
        assertTrue(comparator.compare(-3, 0) < 0);
        assertTrue(comparator.compare(-1.5, -2) > 0);
    }

    @Test
    void comparesLargeLongsWithoutPrecisionLoss() {
        assertTrue(comparator.compare(9007199254740992L, 9007199254740993L) < 0);
        assertTrue(comparator.compare(new BigInteger("100000000000000000000"), Long.MAX_VALUE) > 0);
    }

    @Test
    void comparesStringsLexicographically() {
        assertTrue(comparator.compare("ala", "kot") < 0);
        assertTrue(comparator.compare("10", "2") < 0);
        assertEquals(0, comparator.compare("dom", "dom"));
    }

    @Test
    void sortsNumbersNumerically() {
        List<Object> data = new ArrayList<>(List.of(10, 3, 1.5, -2, 2));

        data.sort(comparator);

        assertEquals(List.of(-2, 1.5, 2, 3, 10), data);
    }

    @Test
    void sortsStringsLexicographically() {
        List<Object> data = new ArrayList<>(List.of("kot", "ala", "dom"));

        data.sort(comparator);

        assertEquals(List.of("ala", "dom", "kot"), data);
    }

    @Test
    void rejectsMixedTypes() {
        assertThrows(IllegalArgumentException.class, () -> comparator.compare(1, "1"));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> comparator.compare(null, 1));
        assertThrows(IllegalArgumentException.class, () -> comparator.compare("a", null));
    }

    @Test
    void rejectsNonFiniteNumbers() {
        assertThrows(IllegalArgumentException.class, () -> comparator.compare(Double.NaN, 1));
    }
}
