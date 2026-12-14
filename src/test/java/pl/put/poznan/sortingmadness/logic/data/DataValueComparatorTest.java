package pl.put.poznan.sortingmadness.logic.data;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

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
