package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;

/**
 * Strategia sortowania (wzorzec Strategia).
 *
 * <p>Każdy algorytm sortujący to osobna klasa implementująca ten interfejs
 * i oznaczona {@code @Component}. Spring rejestruje ją automatycznie
 * w {@link SortingAlgorithmRegistry}, skąd jest wybierana po nazwie w czasie działania.</p>
 *
 * <p>Implementacje są singletonami współdzielonymi przez równoległe żądania,
 * dlatego nie mogą przechowywać stanu sortowania w polach (tylko zmienne lokalne).</p>
 */
public interface SortingAlgorithm {

    /**
     * Zwraca unikalną nazwę algorytmu, używaną w żądaniu (np. {@code "bubble"}).
     * Wielkość liter ma znaczenie.
     *
     * @return nazwa algorytmu
     */
    String getName();

    /**
     * Sortuje listę w miejscu rosnąco według przekazanego komparatora.
     *
     * <p>Algorytm nie zna typu elementów - porównuje je wyłącznie przez
     * {@code comparator.compare(a, b)}.</p>
     *
     * @param data modyfikowalna lista do posortowania
     * @param comparator określa kolejność elementów
     * @param <T> typ elementów listy
     */
    <T> void sort(List<T> data, Comparator<? super T> comparator);
}
