package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sortingmadness.logic.data.InvalidObjectDataException;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SortRequestValidatorTest {

    private static final List<String> ALGORITHMS = List.of(
            "bubble", "insertion", "selection", "merge", "quick", "heap");

    @Test
    void rejectsNullRequestAndMissingOrEmptyData() {
        assertInvalid(null, "Data must not be empty");
        assertInvalid(new SortRequest(null, ALGORITHMS), "Data must not be empty");
        assertInvalid(new SortRequest(List.of(), ALGORITHMS), "Data must not be empty");
    }

    @Test
    void rejectsMixedTypesAndUnsupportedValues() {
        List<List<Object>> invalidData = List.of(
                List.of(1, "a"), List.of("1", 1),
                Collections.singletonList(null), Arrays.asList(1, null), Arrays.asList("a", null),
                List.of(true), List.of(1, Map.of("value", 1)), List.of("a", Map.of("value", 1)), List.of(List.of(1, 2)));

        for (List<Object> data : invalidData) {
            assertInvalid(new SortRequest(data, List.of("bubble")),
                    "Data must contain only finite numbers, only strings or only objects, without nulls or mixed types");
        }
    }

    @Test
    void rejectsNonFiniteNumbers() {
        for (Number value : List.of(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY,
                Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            assertInvalid(new SortRequest(List.of(value), List.of("bubble")),
                    "Data must contain only finite numbers, only strings or only objects, without nulls or mixed types");
        }
    }

    @Test
    void rejectsEmptyAndWhitespaceOnlyTextValues() {
        for (String value : List.of("", " ", "\t", "\n", "\u2003")) {
            assertInvalid(new SortRequest(List.of(value), List.of("bubble")),
                    "Text values must not be blank");
            assertInvalid(new SortRequest(List.of("ala", value), List.of("bubble")),
                    "Text values must not be blank");
        }
    }

    @Test
    void acceptsNonblankTextWithoutTrimmingIt() {
        List<Object> data = List.of(" ala ", "kot dom", "10");
        SortRequest request = new SortRequest(data, List.of("bubble"));

        assertDoesNotThrow(() -> SortRequestValidator.validate(request));

        assertEquals(List.of(" ala ", "kot dom", "10"), request.getData());
    }

    @Test
    void rejectsMissingEmptyOrTooManyAlgorithms() {
        List<String> tooMany = new ArrayList<>(ALGORITHMS);
        tooMany.add("bubble");

        assertInvalid(new SortRequest(List.of(1), null), "Select between 1 and 6 algorithms");
        assertInvalid(new SortRequest(List.of(1), List.of()), "Select between 1 and 6 algorithms");
        assertInvalid(new SortRequest(List.of(1), tooMany), "Select between 1 and 6 algorithms");
    }

    @Test
    void rejectsUnknownBlankNullAndWrongCaseAlgorithmNames() {
        for (String name : Arrays.asList("unknown", "", " ", null, "Bubble", " quick")) {
            assertInvalid(new SortRequest(List.of(1), Collections.singletonList(name)),
                    "Algorithm names must be: bubble, insertion, selection, merge, quick, heap");
        }
    }

    @Test
    void rejectsDuplicateAlgorithms() {
        assertInvalid(new SortRequest(List.of(1), List.of("quick", "quick")),
                "Algorithm names must be unique");
    }

    @Test
    void acceptsOneThroughSixDistinctAlgorithmsWithNumericOrTextData() {
        for (int count = 1; count <= ALGORITHMS.size(); count++) {
            List<String> selected = ALGORITHMS.subList(0, count);
            assertDoesNotThrow(() -> SortRequestValidator.validate(
                    new SortRequest(List.of(3, -1, 2.5), selected)));
            assertDoesNotThrow(() -> SortRequestValidator.validate(
                    new SortRequest(List.of("kot", "ala"), selected)));
        }
        for (String algorithm : ALGORITHMS) {
            assertDoesNotThrow(() -> SortRequestValidator.validate(
                    new SortRequest(List.of(1), List.of(algorithm))));
        }
    }

    @Test
    void acceptsFiniteNumberTypesWithoutChangingTheRequest() {
        List<Object> data = List.of(3, -1L, 2.5f, 4.25,
                new BigDecimal("1.234567890123456789"), new BigInteger("9007199254740993"));
        SortRequest request = new SortRequest(data, ALGORITHMS);

        assertDoesNotThrow(() -> SortRequestValidator.validate(request));

        assertSame(data, request.getData());
        assertSame(ALGORITHMS, request.getAlgorithms());
        assertEquals(List.of(3, -1L, 2.5f, 4.25,
                new BigDecimal("1.234567890123456789"), new BigInteger("9007199254740993")), data);
    }

    @Test
    void acceptsObjectsWithNumericOrTextProperty() {
        assertDoesNotThrow(() -> SortRequestValidator.validate(new SortRequest(
                List.of(Map.of("age", 20), Map.of("age", 30.5)), ALGORITHMS, "age")));
        assertDoesNotThrow(() -> SortRequestValidator.validate(new SortRequest(
                List.of(Map.of("name", "Ala"), Map.of("name", "Jan")), ALGORITHMS, "name")));
    }

    @Test
    void rejectsMissingOrBlankPropertyForObjects() {
        for (String property : Arrays.asList(null, "", " ", "\t")) {
            assertThrows(InvalidObjectDataException.class, () -> SortRequestValidator.validate(
                    new SortRequest(List.of(Map.of("age", 20)), ALGORITHMS, property)));
        }
    }

    @Test
    void rejectsPropertyForNonObjectData() {
        assertInvalid(new SortRequest(List.of(1, 2), ALGORITHMS, "age"),
                "Property is only supported for an array of objects");
        assertInvalid(new SortRequest(List.of("ala", "kot"), ALGORITHMS, "name"),
                "Property is only supported for an array of objects");
    }

    @Test
    void rejectsInvalidObjectPropertyValues() {
        List<List<Object>> invalid = List.of(
                List.of(Map.of("name", "Ala")),
                List.of(Collections.singletonMap("age", null)),
                List.of(Map.of("age", true)),
                List.of(Map.of("age", Map.of("value", 1))),
                List.of(Map.of("age", Double.POSITIVE_INFINITY)),
                List.of(Map.of("age", 1), Map.of("age", "two")));
        for (List<Object> data : invalid) {
            assertThrows(InvalidObjectDataException.class,
                    () -> SortRequestValidator.validate(new SortRequest(data, ALGORITHMS, "age")));
        }
        assertInvalid(new SortRequest(List.of(Map.of("name", " ")), ALGORITHMS, "name"),
                "Text values must not be blank");
    }

    private void assertInvalid(SortRequest request, String expectedMessage) {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> SortRequestValidator.validate(request));
        assertEquals(expectedMessage, exception.getMessage());
    }
}
