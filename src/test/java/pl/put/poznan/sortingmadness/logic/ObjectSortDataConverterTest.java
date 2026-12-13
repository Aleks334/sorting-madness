package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import pl.put.poznan.sortingmadness.logic.ObjectSortDataConverter.SortableObject;

class ObjectSortDataConverterTest {

    static Stream<SortingAlgorithm> allAlgorithms() {
        return Stream.of(
                new BubbleSort(),
                new InsertionSort(),
                new SelectionSort(),
                new MergeSort(),
                new QuickSort(),
                new HeapSort()
        );
    }

    /** Tworzy obiekt tak, jak zdeserializowałby go JSON: mapa z zachowaną kolejnością własności. */
    private static Map<String, Object> person(String name, Object age) {
        Map<String, Object> person = new LinkedHashMap<>();
        person.put("name", name);
        person.put("age", age);
        return person;
    }

    /** Wyciąga własność "name" z każdego obiektu - wygodne do sprawdzania kolejności. */
    private static List<Object> namesOf(List<Object> objects) {
        List<Object> names = new ArrayList<>();
        for (Object object : objects) {
            names.add(((Map<?, ?>) object).get("name"));
        }
        return names;
    }

    // --- konwersja obiektów na dane do sortowania ---

    @Test
    void convertsObjectsToKeysPositionsAndOriginalObjects() {
        Map<String, Object> ala = person("Ala", 30);
        Map<String, Object> ola = person("Ola", 25);

        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(List.of(ala, ola), "age");

        assertEquals(2, items.size());
        assertEquals(30, items.get(0).getKey());
        assertEquals(0, items.get(0).getPosition());
        assertSame(ala, items.get(0).getObject());
        assertEquals(25, items.get(1).getKey());
        assertEquals(1, items.get(1).getPosition());
        assertSame(ola, items.get(1).getObject());
    }

    @Test
    void usesTheRequestedProperty() {
        List<Object> objects = List.of(person("Ala", 30), person("Ola", 25));

        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "name");

        assertEquals("Ala", items.get(0).getKey());
        assertEquals("Ola", items.get(1).getKey());
    }

    @Test
    void doesNotModifyInput() {
        Map<String, Object> ala = person("Ala", 30);
        Map<String, Object> ola = person("Ola", 25);
        List<Object> objects = new ArrayList<>(List.of(ala, ola));

        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "age");
        items.sort(ObjectSortDataConverter.comparator());

        assertEquals(2, objects.size());
        assertSame(ala, objects.get(0));
        assertSame(ola, objects.get(1));
        assertEquals(person("Ala", 30), ala);
        assertEquals(person("Ola", 25), ola);
    }

    @Test
    void rejectsInvalidInput() {
        List<Object> valid = List.of(person("Ala", 30));
        List<Object> mixed = List.of(person("Ala", 30), person("Ola", "25"));

        assertThrows(InvalidObjectDataException.class,
                () -> ObjectSortDataConverter.toSortableObjects(List.of(), "age"));
        assertThrows(InvalidObjectDataException.class,
                () -> ObjectSortDataConverter.toSortableObjects(valid, "salary"));
        assertThrows(InvalidObjectDataException.class,
                () -> ObjectSortDataConverter.toSortableObjects(valid, " "));
        assertThrows(InvalidObjectDataException.class,
                () -> ObjectSortDataConverter.toSortableObjects(mixed, "age"));
    }

    // --- komparator ---

    @Test
    void comparatorOrdersNumbersNumericallyNotAsText() {
        List<Object> objects = List.of(person("a", 10), person("b", 9), person("c", 100), person("d", 2));
        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "age");

        items.sort(ObjectSortDataConverter.comparator());

        assertEquals(List.of("d", "b", "a", "c"), namesOf(ObjectSortDataConverter.toObjects(items)));
    }

    @Test
    void comparatorOrdersTextsLexicographically() {
        // leksykograficznie "10" < "9", mimo że liczbowo byłoby odwrotnie
        List<Object> objects = List.of(person("kot", 1), person("10", 2), person("9", 3), person("ala", 4));
        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "name");

        items.sort(ObjectSortDataConverter.comparator());

        assertEquals(List.of("10", "9", "ala", "kot"), namesOf(ObjectSortDataConverter.toObjects(items)));
    }

    @Test
    void comparatorUsesInputPositionForEqualKeys() {
        List<Object> objects = List.of(person("a", 1), person("b", 1), person("c", 1));
        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "age");
        Comparator<SortableObject> comparator = ObjectSortDataConverter.comparator();

        assertTrue(comparator.compare(items.get(0), items.get(1)) < 0);
        assertTrue(comparator.compare(items.get(1), items.get(0)) > 0);
        assertTrue(comparator.compare(items.get(1), items.get(2)) < 0);
        assertEquals(0, comparator.compare(items.get(1), items.get(1)));
    }

    // --- powrót do obiektów ---

    @Test
    void toObjectsReturnsOriginalObjectsInGivenOrder() {
        Map<String, Object> ala = person("Ala", 30);
        Map<String, Object> ola = person("Ola", 25);
        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(List.of(ala, ola), "age");

        Collections.reverse(items); // lista musi być modyfikowalna, bo algorytmy sortują w miejscu
        List<Object> objects = ObjectSortDataConverter.toObjects(items);

        assertEquals(2, objects.size());
        assertSame(ola, objects.get(0));
        assertSame(ala, objects.get(1));
    }

    @Test
    void toObjectsRejectsNull() {
        assertThrows(NullPointerException.class, () -> ObjectSortDataConverter.toObjects(null));
    }

    // --- współpraca z prawdziwymi algorytmami sortującymi ---

    @ParameterizedTest(name = "{0}: obiekty o równych kluczach")
    @MethodSource("allAlgorithms")
    void everyAlgorithmReturnsTheSameOrderForEqualKeys(SortingAlgorithm algorithm) {
        List<Object> objects = List.of(
                person("Ala", 30), person("Bob", 25), person("Cyd", 30), person("Dan", 25),
                person("Eve", 30), person("Fil", 20), person("Gus", 25));
        List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "age");

        algorithm.sort(items, ObjectSortDataConverter.comparator());

        // rosnąco po wieku, a w obrębie tego samego wieku w kolejności z wejścia
        assertEquals(List.of("Fil", "Bob", "Dan", "Gus", "Ala", "Cyd", "Eve"),
                namesOf(ObjectSortDataConverter.toObjects(items)));
    }

    @ParameterizedTest(name = "{0}: losowe dane, własność {1}")
    @MethodSource("algorithmsWithProperties")
    void everyAlgorithmSortsLikeReferenceSort(SortingAlgorithm algorithm, String property) {
        Random random = new Random(42);
        List<Object> objects = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            objects.add(person("p" + i, random.nextInt(20))); // dużo powtórzeń wieku
        }

        List<SortableObject> expected = ObjectSortDataConverter.toSortableObjects(objects, property);
        expected.sort(ObjectSortDataConverter.comparator());
        List<SortableObject> actual = ObjectSortDataConverter.toSortableObjects(objects, property);
        algorithm.sort(actual, ObjectSortDataConverter.comparator());

        assertEquals(ObjectSortDataConverter.toObjects(expected), ObjectSortDataConverter.toObjects(actual));
    }

    static Stream<Arguments> algorithmsWithProperties() {
        return allAlgorithms().flatMap(algorithm -> Stream.of("age", "name")
                .map(property -> Arguments.of(algorithm, property)));
    }
}
