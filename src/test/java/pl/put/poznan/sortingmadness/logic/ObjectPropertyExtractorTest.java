package pl.put.poznan.sortingmadness.logic;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ObjectPropertyExtractorTest {

    /** Tworzy obiekt tak, jak zdeserializowałby go JSON: mapa, w której wartość może być null. */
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

    static Stream<Object> unsupportedValues() {
        return Stream.of(true, List.of(1, 2), Map.of("a", 1));
    }

    static Stream<Number> nonFiniteNumbers() {
        return Stream.of(Double.NaN, Double.POSITIVE_INFINITY, Float.NaN, Float.NEGATIVE_INFINITY);
    }

    // --- poprawne dane ---

    @Test
    void extractsNumbersInInputOrder() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25), person("Ela", 41));

        assertEquals(List.of(30, 25, 41), ObjectPropertyExtractor.extractValues(objects, "age"));
    }

    @Test
    void extractsTextsInInputOrder() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25), person("Ela", 41));

        assertEquals(List.of("Ala", "Ola", "Ela"), ObjectPropertyExtractor.extractValues(objects, "name"));
    }

    @Test
    void acceptsDifferentNumberTypesInOneProperty() {
        BigInteger big = new BigInteger("100000000000000000000");
        List<Object> objects = List.of(person("a", 1), person("b", 2L), person("c", 3.5),
                person("d", big), person("e", new BigDecimal("0.25")));

        assertEquals(List.of(1, 2L, 3.5, big, new BigDecimal("0.25")),
                ObjectPropertyExtractor.extractValues(objects, "age"));
    }

    @Test
    void acceptsEmptyTextAsValue() {
        List<Object> objects = List.of(person("", 1), person("Ala", 2));

        assertEquals(List.of("", "Ala"), ObjectPropertyExtractor.extractValues(objects, "name"));
    }

    @Test
    void acceptsSingleObject() {
        List<Object> objects = List.of(person("Ala", 30));

        assertEquals(List.of(30), ObjectPropertyExtractor.extractValues(objects, "age"));
    }

    @Test
    void returnsUnmodifiableList() {
        List<Object> objects = List.of(person("Ala", 30));

        List<Object> values = ObjectPropertyExtractor.extractValues(objects, "age");

        assertThrows(UnsupportedOperationException.class, () -> values.add(1));
    }

    @Test
    void doesNotModifyInput() {
        Map<String, Object> ala = person("Ala", 30);
        List<Object> objects = new ArrayList<>(List.of(ala, person("Ola", 25)));

        ObjectPropertyExtractor.extractValues(objects, "age");

        assertEquals(2, objects.size());
        assertEquals(person("Ala", 30), ala);
    }

    // --- niepoprawny zbiór danych ---

    @Test
    void rejectsNullDataSet() {
        assertRejected(null, "age");
    }

    @Test
    void rejectsEmptyDataSet() {
        assertRejected(List.of(), "age");
    }

    @Test
    void rejectsElementThatIsNotAnObject() {
        List<Object> objects = List.of(person("Ala", 30), 5);

        assertTrue(assertRejected(objects, "age").getMessage().contains("indeksie 1"));
    }

    @Test
    void rejectsNullElement() {
        List<Object> objects = Arrays.asList(person("Ala", 30), null);

        assertTrue(assertRejected(objects, "age").getMessage().contains("indeksie 1"));
    }

    // --- niepoprawna nazwa własności ---

    @Test
    void rejectsNullPropertyName() {
        assertRejected(List.of(person("Ala", 30)), null);
    }

    @Test
    void rejectsBlankPropertyName() {
        List<Object> objects = List.of(person("Ala", 30));

        assertRejected(objects, "");
        assertRejected(objects, "   ");
    }

    @Test
    void rejectsPropertyThatNoObjectHas() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25));

        InvalidObjectDataException exception = assertRejected(objects, "salary");

        assertTrue(exception.getMessage().contains("nie ma własności"));
        assertTrue(exception.getMessage().contains("'salary'"));
        assertTrue(exception.getMessage().contains("indeksie 0"));
    }

    @Test
    void rejectsPropertyMissingInSomeObjects() {
        Map<String, Object> withoutAge = new LinkedHashMap<>();
        withoutAge.put("name", "Ela");
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25), withoutAge);

        InvalidObjectDataException exception = assertRejected(objects, "age");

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

    @ParameterizedTest(name = "nieobsługiwany typ: {0}")
    @MethodSource("unsupportedValues")
    void rejectsUnsupportedValueTypes(Object unsupported) {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", unsupported));

        assertTrue(assertRejected(objects, "age").getMessage().contains("indeksie 1"));
    }

    @ParameterizedTest(name = "liczba nieskończona lub NaN: {0}")
    @MethodSource("nonFiniteNumbers")
    void rejectsNonFiniteNumbers(Number nonFinite) {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", nonFinite));

        assertTrue(assertRejected(objects, "age").getMessage().contains("indeksie 1"));
    }

    @Test
    void rejectsMixOfNumbersAndTexts() {
        List<Object> numbersFirst = List.of(person("Ala", 30), person("Ola", "25"));
        List<Object> textsFirst = List.of(person("Ala", "30"), person("Ola", 25));

        assertTrue(assertRejected(numbersFirst, "age").getMessage().contains("indeksie 1"));
        assertTrue(assertRejected(textsFirst, "age").getMessage().contains("indeksie 1"));
    }
}
