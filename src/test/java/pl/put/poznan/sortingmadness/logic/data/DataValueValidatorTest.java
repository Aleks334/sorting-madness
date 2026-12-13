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

    static Stream<Object> unsupportedValues() {
        return Stream.of(true, List.of(1, 2), Map.of("a", 1));
    }

    static Stream<Number> nonFiniteNumbers() {
        return Stream.of(Double.NaN, Double.POSITIVE_INFINITY, Float.NaN, Float.NEGATIVE_INFINITY);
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

    @Test
    void acceptsSingleValue() {
        assertDoesNotThrow(() -> DataValueValidator.validateValues(List.of(42)));
    }

    // --- niepoprawny zbiór danych ---

    @Test
    void rejectsNullDataSet() {
        assertRejected(null);
    }

    @Test
    void rejectsEmptyDataSet() {
        assertRejected(List.of());
    }

    // --- niepoprawne wartości ---

    @Test
    void rejectsNullValue() {
        InvalidSortDataException exception = assertRejected(Arrays.asList(1, null));

        assertTrue(exception.getMessage().contains("indeksie 1"));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    void rejectsSingleNullValue() {
        assertTrue(assertRejected(Arrays.asList((Object) null)).getMessage().contains("indeksie 0"));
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
