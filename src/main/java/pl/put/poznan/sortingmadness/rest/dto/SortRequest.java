package pl.put.poznan.sortingmadness.rest.dto;

import java.util.List;

/**
 * Żądanie JSON sortowania jednego zbioru danych wybranymi algorytmami.
 *
 * <p>Tablica {@code data} musi zawierać wyłącznie liczby skończone albo wyłącznie
 * niepuste teksty, bez wartości null i mieszania typów. Teksty złożone wyłącznie
 * z białych znaków są niedozwolone. Różne typy liczbowe mogą występować razem.
 * Tablica {@code algorithms}
 * wskazuje od jednej do sześciu różnych nazw z uwzględnieniem wielkości liter:
 * {@code bubble}, {@code insertion}, {@code selection}, {@code merge},
 * {@code quick} i {@code heap}.</p>
 *
 * <p>Ten obiekt DTO przechowuje wartości bez ich walidacji ani kopiowania.
 * Za walidację żądania odpowiada warstwa REST.</p>
 */
public class SortRequest {

    private List<Object> data;
    private List<String> algorithms;

    /** Tworzy puste żądanie na potrzeby deserializacji JSON. */
    public SortRequest() {
    }

    /**
     * Tworzy żądanie, zachowując referencje do przekazanych list.
     *
     * @param data nieposortowane liczby albo teksty
     * @param algorithms nazwy algorytmów w żądanej kolejności wykonania
     */
    public SortRequest(List<Object> data, List<String> algorithms) {
        this.data = data;
        this.algorithms = algorithms;
    }

    /**
     * Zwraca dane wejściowe zapisywane w tablicy JSON {@code data}.
     *
     * @return zapisana lista danych albo {@code null}, jeśli jej nie ustawiono
     */
    public List<Object> getData() {
        return data;
    }

    /**
     * Ustawia dane wejściowe bez kopiowania ani walidacji.
     *
     * @param data nieposortowane liczby albo teksty
     */
    public void setData(List<Object> data) {
        this.data = data;
    }

    /**
     * Zwraca nazwy zapisywane w tablicy JSON {@code algorithms}.
     *
     * @return zapisane nazwy w kolejności z żądania albo {@code null}, jeśli ich nie ustawiono
     */
    public List<String> getAlgorithms() {
        return algorithms;
    }

    /**
     * Ustawia nazwy algorytmów bez kopiowania ani walidacji.
     *
     * @param algorithms od jednej do sześciu różnych obsługiwanych nazw w kolejności wykonania
     */
    public void setAlgorithms(List<String> algorithms) {
        this.algorithms = algorithms;
    }
}
