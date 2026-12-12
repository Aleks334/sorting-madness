package pl.put.poznan.sortingmadness.rest.dto;

/**
 * Czas wykonania jednego algorytmu, zapisywany jako pola {@code algorithm}
 * i {@code timeMs} w pomiarze odpowiedzi {@link SortResponse}.
 *
 * <p>Czas jest wyrażony w milisekundach, z częścią ułamkową dla pomiarów
 * krótszych niż jedna milisekunda. Ten obiekt DTO przechowuje pomiar;
 * nie mierzy czasu ani nie sprawdza jego poprawności.</p>
 */
public class AlgorithmTiming {

    private String algorithm;
    private double timeMs;

    /** Tworzy pusty pomiar na potrzeby deserializacji JSON. */
    public AlgorithmTiming() {
    }

    /**
     * Tworzy pomiar czasu wykonania algorytmu.
     *
     * @param algorithm nazwa wybranego algorytmu
     * @param timeMs zmierzony czas w milisekundach, również z częścią ułamkową
     */
    public AlgorithmTiming(String algorithm, double timeMs) {
        this.algorithm = algorithm;
        this.timeMs = timeMs;
    }

    /**
     * Zwraca nazwę zapisywaną w polu JSON {@code algorithm}.
     *
     * @return zapisana nazwa algorytmu albo {@code null}, jeśli jej nie ustawiono
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * Ustawia nazwę algorytmu bez walidacji.
     *
     * @param algorithm nazwa wybranego algorytmu
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * Zwraca czas zapisywany w polu JSON {@code timeMs}.
     *
     * @return czas w milisekundach wraz z częścią ułamkową
     */
    public double getTimeMs() {
        return timeMs;
    }

    /**
     * Ustawia zmierzony czas bez walidacji.
     *
     * @param timeMs czas w milisekundach, również z częścią ułamkową
     */
    public void setTimeMs(double timeMs) {
        this.timeMs = timeMs;
    }
}
