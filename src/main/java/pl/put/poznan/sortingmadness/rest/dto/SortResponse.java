package pl.put.poznan.sortingmadness.rest.dto;

import java.util.List;

/**
 * Odpowiedź JSON zawierająca jeden posortowany zbiór danych i czasy algorytmów.
 *
 * <p>Tablica {@code data} zawiera liczby w kolejności rosnącej albo teksty
 * w kolejności leksykograficznej albo pełne obiekty uporządkowane według wskazanej
 * własności. Zbiór danych pochodzi z wyniku pierwszego wybranego algorytmu.
 * Tablica {@code timings} zawiera jeden pomiar
 * dla każdego wybranego algorytmu, w kolejności z żądania. Posortowany zbiór
 * danych jest zwracany tylko raz, wspólnie dla wszystkich algorytmów.</p>
 *
 * <p>Ten obiekt DTO przechowuje referencje do przekazanych list bez walidacji
 * ani kopiowania.</p>
 */
public class SortResponse {

    private List<Object> data;
    private List<AlgorithmTiming> timings;

    /** Tworzy pustą odpowiedź na potrzeby deserializacji JSON. */
    public SortResponse() {
    }

    /**
     * Tworzy odpowiedź, zachowując referencje do przekazanych list.
     *
     * @param data jeden posortowany zbiór danych
     * @param timings czasy wykonania w żądanej kolejności algorytmów
     */
    public SortResponse(List<Object> data, List<AlgorithmTiming> timings) {
        this.data = data;
        this.timings = timings;
    }

    /**
     * Zwraca posortowane wartości zapisywane w tablicy JSON {@code data}.
     *
     * @return zapisana posortowana lista albo {@code null}, jeśli jej nie ustawiono
     */
    public List<Object> getData() {
        return data;
    }

    /**
     * Ustawia posortowane dane bez kopiowania ani walidacji.
     *
     * @param data posortowane liczby, teksty albo pełne obiekty
     */
    public void setData(List<Object> data) {
        this.data = data;
    }

    /**
     * Zwraca pomiary zapisywane w tablicy JSON {@code timings}.
     *
     * @return zapisane pomiary w kolejności z żądania albo {@code null}, jeśli ich nie ustawiono
     */
    public List<AlgorithmTiming> getTimings() {
        return timings;
    }

    /**
     * Ustawia czasy poszczególnych algorytmów bez kopiowania ani walidacji.
     *
     * @param timings po jednym pomiarze dla każdego algorytmu, w kolejności z żądania
     */
    public void setTimings(List<AlgorithmTiming> timings) {
        this.timings = timings;
    }
}
