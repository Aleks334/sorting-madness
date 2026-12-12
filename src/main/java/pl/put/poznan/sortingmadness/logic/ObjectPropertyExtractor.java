package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Pobiera z listy obiektów wartości wskazanej własności i sprawdza poprawność wejścia.
 *
 * <p>Obiekty z żądania JSON trafiają do aplikacji jako {@link Map} (nazwa własności
 * na wartość). Klasa upewnia się, że sortowanie według wybranej własności jest w ogóle
 * możliwe, zanim ruszy jakikolwiek algorytm. Dzięki temu błąd w danych nie ujawni się dopiero
 * w trakcie sortowania (jako wyjątek z {@link DataValueComparator}) i nie zaburzy pomiaru czasu.</p>
 *
 * <p>Wejście jest poprawne, gdy:</p>
 * <ul>
 *   <li>lista obiektów nie jest pusta,</li>
 *   <li>nazwa własności nie jest pusta (wielkość liter ma znaczenie),</li>
 *   <li>każdy element listy jest obiektem ({@link Map}),</li>
 *   <li>każdy obiekt ma tę własność, a jej wartość nie jest {@code null},</li>
 *   <li>wartości są skończonymi liczbami albo tekstami, przy czym w jednym zbiorze
 *       nie wolno mieszać liczb z tekstami.</li>
 * </ul>
 *
 * <p>Obsługiwane są tylko własności płaskie (bez zagnieżdżeń typu {@code "adres.miasto"}).</p>
 */
public final class ObjectPropertyExtractor {

    private ObjectPropertyExtractor() {
    }

    /**
     * Zwraca wartości własności {@code property} ze wszystkich obiektów, w kolejności z wejścia.
     *
     * <p>Element o indeksie {@code i} wyniku to wartość własności z obiektu o indeksie {@code i}.
     * Lista wejściowa i same obiekty nie są modyfikowane.</p>
     *
     * @param objects lista obiektów z żądania, każdy jako {@link Map} (nazwa własności na wartość)
     * @param property nazwa własności, według której sortujemy (wielkość liter ma znaczenie)
     * @return niemodyfikowalna lista wartości (same liczby albo same teksty)
     *         tej samej długości co {@code objects}
     * @throws InvalidObjectDataException gdy zbiór danych lub nazwa własności są niepoprawne
     */
    public static List<Object> extractValues(List<?> objects, String property) {
        if (objects == null || objects.isEmpty()) {
            throw new InvalidObjectDataException("Zbiór danych nie może być pusty");
        }
        if (property == null || property.isBlank()) {
            throw new InvalidObjectDataException(
                    "Nazwa własności, według której sortujemy, nie może być pusta");
        }

        List<Object> values = new ArrayList<>(objects.size());
        boolean numbers = false;

        for (int index = 0; index < objects.size(); index++) {
            Object value = readValue(objects.get(index), index, property);
            boolean isNumber = value instanceof Number;

            if (index == 0) {
                numbers = isNumber;
            } else if (isNumber != numbers) {
                throw new InvalidObjectDataException("Własność '" + property
                        + "' musi mieć w całym zbiorze wartości jednego rodzaju (same liczby albo same teksty),"
                        + " ale element o indeksie " + index
                        + " ma inny rodzaj wartości niż element o indeksie 0");
            }

            values.add(value);
        }

        return Collections.unmodifiableList(values);
    }

    /** Czyta i waliduje wartość własności z jednego elementu listy. */
    private static Object readValue(Object element, int index, String property) {
        if (!(element instanceof Map)) {
            throw new InvalidObjectDataException("Element o indeksie " + index
                    + " nie jest obiektem (" + describeType(element) + ")");
        }

        Map<?, ?> object = (Map<?, ?>) element;
        if (!object.containsKey(property)) {
            throw new InvalidObjectDataException("Element o indeksie " + index
                    + " nie ma własności '" + property + "'");
        }

        Object value = object.get(property);
        if (value == null) {
            throw new InvalidObjectDataException("Własność '" + property
                    + "' w elemencie o indeksie " + index + " ma wartość null");
        }
        if (value instanceof Number) {
            if (!isFinite((Number) value)) {
                throw new InvalidObjectDataException("Własność '" + property
                        + "' w elemencie o indeksie " + index + " nie jest skończoną liczbą (" + value + ")");
            }
        } else if (!(value instanceof String)) {
            throw new InvalidObjectDataException("Własność '" + property
                    + "' w elemencie o indeksie " + index + " ma nieobsługiwany typ ("
                    + describeType(value) + "); dozwolone są liczby i teksty");
        }

        return value;
    }

    private static boolean isFinite(Number number) {
        if (number instanceof Double || number instanceof Float) {
            return Double.isFinite(number.doubleValue());
        }
        return true;
    }

    private static String describeType(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName();
    }
}
