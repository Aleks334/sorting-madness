package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Wynik sortowania jednym algorytmem: posortowane dane oraz zmierzony czas wykonania.
 *
 * <p>Obiekt jest niemutowalny - lista {@code sortedData} to niemodyfikowalna kopia.</p>
 *
 * @param <T> typ elementów posortowanej listy
 */
public final class SortResult<T> {

    private static final double NANOS_PER_MILLI = 1_000_000.0;

    private final String algorithmName;
    private final List<T> sortedData;
    private final long executionTimeNanos;

    /**
     * Tworzy wynik sortowania.
     *
     * @param algorithmName nazwa użytego algorytmu
     * @param sortedData posortowane dane (zostaną skopiowane)
     * @param executionTimeNanos czas wykonania sortowania w nanosekundach
     * @throws NullPointerException gdy {@code algorithmName} lub {@code sortedData} jest {@code null}
     * @throws IllegalArgumentException gdy {@code executionTimeNanos} jest ujemny
     */
    public SortResult(String algorithmName, List<T> sortedData, long executionTimeNanos) {
        this.algorithmName = Objects.requireNonNull(algorithmName, "algorithmName must not be null");
        Objects.requireNonNull(sortedData, "sortedData must not be null");

        if (executionTimeNanos < 0) {
            throw new IllegalArgumentException(
                    "executionTimeNanos must not be negative: " + executionTimeNanos);
        }

        this.sortedData = Collections.unmodifiableList(new ArrayList<>(sortedData));
        this.executionTimeNanos = executionTimeNanos;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    /**
     * Zwraca posortowane dane.
     *
     * @return niemodyfikowalna lista posortowanych elementów
     */
    public List<T> getSortedData() {
        return sortedData;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    /**
     * Zwraca czas wykonania w milisekundach, z częścią ułamkową.
     *
     * <p>Wartość ułamkowa jest potrzebna, bo dla małych danych sortowanie trwa
     * często krócej niż 1 ms.</p>
     *
     * @return czas wykonania w milisekundach
     */
    public double getExecutionTimeMillis() {
        return executionTimeNanos / NANOS_PER_MILLI;
    }
}
