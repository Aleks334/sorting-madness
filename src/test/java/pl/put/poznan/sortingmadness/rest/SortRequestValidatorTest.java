package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SortRequestValidatorTest {

    @Test
    void rejectsNullRequest() {
        assertInvalid(null, "Request must not be null");
    }

    @Test
    void rejectsMoreThanSixAlgorithms() {
        assertInvalid(new SortRequest(List.of(1),
                List.of("bubble", "insertion", "selection", "merge", "quick", "heap", "extra")),
                "Select between 1 and 6 algorithms");
    }

    @Test
    void acceptsOneThroughSixAlgorithms() {
        List<String> algorithms = List.of("bubble", "insertion", "selection", "merge", "quick", "heap");
        for (int count = 1; count <= algorithms.size(); count++) {
            List<String> selected = algorithms.subList(0, count);
            assertDoesNotThrow(() -> SortRequestValidator.validate(new SortRequest(List.of(1), selected)));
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
    void rejectsBlankObjectSortKey() {
        for (String value : List.of("", " ", "\t")) {
            assertInvalid(new SortRequest(List.of(Map.of("name", value)), List.of("quick"), "name"),
                    "Text values must not be blank");
        }
    }

    @Test
    void checksOnlyTheSelectedObjectProperty() {
        assertDoesNotThrow(() -> SortRequestValidator.validate(new SortRequest(
                List.of(Map.of("age", 20, "name", "")), List.of("quick"), "age")));
    }

    @Test
    void preservesNonblankTextAndInputLists() {
        List<Object> data = List.of(" ala ", "kot dom", "10");
        List<String> algorithms = List.of("quick");
        SortRequest request = new SortRequest(data, algorithms);

        assertDoesNotThrow(() -> SortRequestValidator.validate(request));

        assertSame(data, request.getData());
        assertSame(algorithms, request.getAlgorithms());
        assertEquals(List.of(" ala ", "kot dom", "10"), data);
    }

    private void assertInvalid(SortRequest request, String expectedMessage) {
        InvalidSortRequestException exception = assertThrows(InvalidSortRequestException.class,
                () -> SortRequestValidator.validate(request));
        assertEquals(expectedMessage, exception.getMessage());
    }
}
