package pl.put.poznan.sortingmadness.logic.data;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Reguły poprawności samych wartości (typy, NaN, nieskończoności) testuje {@link DataValueValidatorTest};
 * tutaj sprawdzamy tylko logikę specyficzną dla obiektów i to, że błąd wartości zgłaszany jest
 * jako {@link InvalidObjectDataException}.
 */
class ObjectPropertyExtractorTest {

    private static Map<String, Object> person(String name, Object age) {
        Map<String, Object> person = new LinkedHashMap<>();
        person.put("name", name);
        person.put("age", age);
        return person;
    }

    private static InvalidObjectDataException assertRejected(List<?> objects, String property) {
        return assertThrows(InvalidObjectDataException.class,
                () -> ObjectPropertyExtractor.extractValues(objects, property));
    }

    @Test
    void extractsValuesInInputOrder() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25), person("Ela", 41));

        assertEquals(List.of(30, 25, 41), ObjectPropertyExtractor.extractValues(objects, "age"));
    }

    @Test
    void returnsUnmodifiableList() {
        List<Object> objects = List.of(person("Ala", 30));

        List<Object> values = ObjectPropertyExtractor.extractValues(objects, "age");

        assertThrows(UnsupportedOperationException.class, () -> values.add(1));
    }

    // --- niepoprawny zbiór danych ---

    @Test
    void rejectsNullOrEmptyDataSet() {
        assertRejected(null, "age");
        assertRejected(List.of(), "age");
    }

    @Test
    void rejectsElementThatIsNotAnObject() {
        List<Object> notAnObject = List.of(person("Ala", 30), 5);
        List<Object> nullElement = Arrays.asList(person("Ala", 30), null);

        assertTrue(assertRejected(notAnObject, "age").getMessage().contains("indeksie 1"));
        assertTrue(assertRejected(nullElement, "age").getMessage().contains("indeksie 1"));
    }

    // --- niepoprawna nazwa własności ---

    @Test
    void rejectsNullOrBlankPropertyName() {
        List<Object> objects = List.of(person("Ala", 30));

        assertRejected(objects, null);
        assertRejected(objects, "");
        assertRejected(objects, "   ");
    }

    @Test
    void rejectsPropertyMissingInSomeObjects() {
        Map<String, Object> withoutAge = new LinkedHashMap<>();
        withoutAge.put("name", "Ela");
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25), withoutAge);

        InvalidObjectDataException exception = assertRejected(objects, "age");

        assertTrue(exception.getMessage().contains("nie ma własności"));
        assertTrue(exception.getMessage().contains("'age'"));
        assertTrue(exception.getMessage().contains("indeksie 2"));
    }

    @Test
    void propertyNameMustMatchExactly() {
        List<Object> objects = List.of(person("Ala", 30));

        assertRejected(objects, "Age");
        assertRejected(objects, " age");
        assertRejected(objects, "age ");
    }

    // --- niepoprawne wartości własności ---

    @Test
    void rejectsNullValue() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", null));

        InvalidObjectDataException exception = assertRejected(objects, "age");

        assertTrue(exception.getMessage().contains("indeksie 1"));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    void rejectsMixOfNumbersAndTexts() {
        List<Object> numbersFirst = List.of(person("Ala", 30), person("Ola", "25"));
        List<Object> textsFirst = List.of(person("Ala", "30"), person("Ola", 25));

        assertTrue(assertRejected(numbersFirst, "age").getMessage().contains("indeksie 1"));
        assertTrue(assertRejected(textsFirst, "age").getMessage().contains("indeksie 1"));
    }
}
