package pl.put.poznan.sortingmadness.rest.dto;

import java.util.List;

/**
 * Żądanie JSON sortowania jednego zbioru danych wybranymi algorytmami.
 *
 * <p>Tablica {@code data} musi zawierać wyłącznie liczby skończone albo wyłącznie
 * niepuste teksty albo wyłącznie obiekty, bez wartości null i mieszania typów.
 * Dla obiektów pole {@code property} wskazuje wspólną własność do sortowania;
 * jej wartości muszą być liczbami albo tekstami jednego rodzaju.
 * Teksty złożone wyłącznie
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
    private String property;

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
        this(data, algorithms, null);
    }

    /**
     * Tworzy żądanie sortowania obiektów według wskazanej własności.
     *
     * @param data nieposortowane obiekty
     * @param algorithms nazwy algorytmów w żądanej kolejności wykonania
     * @param property nazwa płaskiej własności wspólnej dla wszystkich obiektów
     */
    public SortRequest(List<Object> data, List<String> algorithms, String property) {
        this.data = data;
        this.algorithms = algorithms;
        this.property = property;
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
     * @param data nieposortowane liczby, teksty albo obiekty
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

    /**
     * Zwraca nazwę własności używanej do sortowania obiektów.
     *
     * @return nazwa własności albo {@code null} dla prostego zbioru wartości
     */
    public String getProperty() {
        return property;
    }

    /**
     * Ustawia nazwę własności bez walidacji.
     *
     * @param property wymagana dla obiektów nazwa własności; {@code null} dla liczb i tekstów
     */
    public void setProperty(String property) {
        this.property = property;
    }
}
