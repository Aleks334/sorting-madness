package pl.put.poznan.sortingmadness.logic.data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DataValueValidatorTest {

    private static InvalidSortDataException assertRejected(List<?> values) {
        return assertThrows(InvalidSortDataException.class, () -> DataValueValidator.validateValues(values));
    }

    /** Typy, które Jackson tworzy z JSON, a których nie umiemy sortować (wartość logiczna, obiekt). */
    static Stream<Object> unsupportedValues() {
        return Stream.of(true, Map.of("a", 1));
    }

    static Stream<Number> nonFiniteNumbers() {
        return Stream.of(Double.NaN, Double.POSITIVE_INFINITY);
    }

    // --- poprawne dane ---

    @Test
    void acceptsDifferentNumberTypes() {
        List<Object> values = List.of(1, 2L, 3.5, new BigInteger("100000000000000000000"), new BigDecimal("0.25"));

        assertDoesNotThrow(() -> DataValueValidator.validateValues(values));
    }

    @Test
    void acceptsTextsIncludingEmptyText() {
        assertDoesNotThrow(() -> DataValueValidator.validateValues(List.of("", "Ala", "10")));
    }

    // --- niepoprawny zbiór danych ---

    @Test
    void rejectsNullOrEmptyDataSet() {
        assertRejected(null);
        assertRejected(List.of());
    }

    // --- niepoprawne wartości ---

    @Test
    void rejectsNullValue() {
        InvalidSortDataException exception = assertRejected(Arrays.asList(1, null));

        assertTrue(exception.getMessage().contains("indeksie 1"));
        assertTrue(exception.getMessage().contains("null"));
    }

    @ParameterizedTest(name = "nieobsługiwany typ: {0}")
    @MethodSource("unsupportedValues")
    void rejectsUnsupportedValueTypes(Object unsupported) {
        assertTrue(assertRejected(List.of(1, unsupported)).getMessage().contains("indeksie 1"));
    }

    @ParameterizedTest(name = "liczba nieskończona lub NaN: {0}")
    @MethodSource("nonFiniteNumbers")
    void rejectsNonFiniteNumbers(Number nonFinite) {
        assertTrue(assertRejected(List.of(1, nonFinite)).getMessage().contains("indeksie 1"));
    }

    @Test
    void rejectsMixOfNumbersAndTexts() {
        assertTrue(assertRejected(List.of(30, "25")).getMessage().contains("indeksie 1"));
        assertTrue(assertRejected(List.of("30", 25)).getMessage().contains("indeksie 1"));
    }
}
