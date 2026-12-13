package pl.put.poznan.sortingmadness.logic.data;

import java.math.BigDecimal;
import java.util.Comparator;

/**
 * Komparator wartości z żądania: liczby porównuje numerycznie, teksty leksykograficznie.
 *
 * <p>Dane z JSON trafiają jako mieszanka typów ({@code Integer}, {@code Long},
 * {@code BigInteger}, {@code Double}), których nie da się porównać wprost.
 * Liczby są zamieniane na {@link BigDecimal}, więc porównanie jest dokładne
 * niezależnie od typu, także dla dużych wartości {@code long}.</p>
 */
public final class DataValueComparator implements Comparator<Object> {

    public static final DataValueComparator INSTANCE = new DataValueComparator();

    private DataValueComparator() {
    }

    /**
     * Porównuje dwie wartości tego samego rodzaju.
     *
     * @param a pierwsza wartość ({@link Number} albo {@link String})
     * @param b druga wartość tego samego rodzaju co {@code a}
     * @return wynik ujemny, zero lub dodatni jak w {@link Comparator#compare}
     * @throws IllegalArgumentException gdy wartości są {@code null}, różnego rodzaju
     *         lub nieobsługiwanego typu
     */
    @Override
    public int compare(Object a, Object b) {
        if (a instanceof Number && b instanceof Number) {
            return toBigDecimal((Number) a).compareTo(toBigDecimal((Number) b));
        }
        if (a instanceof String && b instanceof String) {
            return ((String) a).compareTo((String) b);
        }
        throw new IllegalArgumentException("Cannot compare values: " + describe(a) + " and " + describe(b));
    }

    private static BigDecimal toBigDecimal(Number number) {
        if (number instanceof BigDecimal) {
            return (BigDecimal) number;
        }
        try {
            return new BigDecimal(number.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cannot compare non-finite number: " + number, e);
        }
    }

    private static String describe(Object value) {
        return value == null ? "null" : value + " (" + value.getClass().getSimpleName() + ")";
    }
}
