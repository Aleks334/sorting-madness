package pl.put.poznan.sortingmadness.logic.data;

import java.util.List;
import java.util.function.Function;

/**
 * Wspólne reguły poprawności wartości, według których można sortować.
 *
 * <p>Wartość jest poprawna, gdy nie jest {@code null} i jest skończoną liczbą albo tekstem -
 * tylko takie wartości umie porównać {@link DataValueComparator}. Reguły są sprawdzane przed
 * uruchomieniem algorytmów, dzięki czemu błąd w danych nie ujawni się dopiero w trakcie
 * sortowania i nie zaburzy pomiaru czasu.</p>
 */
public final class DataValueValidator {

    private DataValueValidator() {
    }

    /**
     * Sprawdza, czy prosty (jednowymiarowy) zbiór wartości nadaje się do sortowania.
     *
     * <p>Zbiór jest poprawny, gdy nie jest pusty, każdy element jest skończoną liczbą albo
     * tekstem, a liczby nie są mieszane z tekstami. Lista nie jest modyfikowana.</p>
     *
     * @param values wartości do posortowania
     * @throws InvalidSortDataException gdy zbiór jest {@code null} lub pusty, element jest
     *         niepoprawny albo w zbiorze są jednocześnie liczby i teksty
     */
    public static void validateValues(List<?> values) {
        if (values == null || values.isEmpty()) {
            throw new InvalidSortDataException("Zbiór danych nie może być pusty");
        }

        boolean numbers = false;
        for (int index = 0; index < values.size(); index++) {
            Object value = values.get(index);
            requireSupportedValue(value, "Element o indeksie " + index, InvalidSortDataException::new);
            boolean isNumber = value instanceof Number;

            if (index == 0) {
                numbers = isNumber;
            } else if (isNumber != numbers) {
                throw new InvalidSortDataException("Zbiór musi zawierać wartości jednego rodzaju"
                        + " (same liczby albo same teksty), ale element o indeksie " + index
                        + " ma inny rodzaj wartości niż element o indeksie 0");
            }
        }
    }

    /**
     * Sprawdza, czy pojedyncza wartość nadaje się do sortowania.
     *
     * @param value sprawdzana wartość
     * @param subject początek komunikatu opisujący, skąd pochodzi wartość,
     *        np. {@code "Własność 'age' w elemencie o indeksie 1"}
     * @param error tworzy wyjątek z gotowego komunikatu
     * @throws InvalidSortDataException (utworzony przez {@code error}) gdy wartość jest
     *         {@code null}, nie jest skończoną liczbą albo ma nieobsługiwany typ
     */
    static void requireSupportedValue(Object value, String subject,
            Function<String, ? extends InvalidSortDataException> error) {
        if (value == null) {
            throw error.apply(subject + " ma wartość null");
        }
        if (value instanceof Number) {
            if (!isFinite((Number) value)) {
                throw error.apply(subject + " nie jest skończoną liczbą (" + value + ")");
            }
        } else if (!(value instanceof String)) {
            throw error.apply(subject + " ma nieobsługiwany typ ("
                    + describeType(value) + "); dozwolone są liczby i teksty");
        }
    }

    static String describeType(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName();
    }

    private static boolean isFinite(Number number) {
        if (number instanceof Double || number instanceof Float) {
            return Double.isFinite(number.doubleValue());
        }
        return true;
    }
}
