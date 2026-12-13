package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania przez wstawianie (Insertion Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora,
 * wstawiając kolejne elementy w odpowiednie miejsce posortowanego prefiksu
 * (złożoność {@code O(n)} dla danych już posortowanych, {@code O(n^2)} w przypadku
 * średnim i pesymistycznym, pamięć {@code O(1)}, stabilny).</p>
 */
@Component
public class InsertionSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "insertion"}
     */
    @Override
    public String getName() {
        return "insertion";
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException gdy {@code data} lub {@code comparator} jest {@code null}
     */
    @Override
    public <T> void sort(List<T> data, Comparator<? super T> comparator) {
        Objects.requireNonNull(data, "data must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        int n = data.size();
        for (int i = 1; i < n; i++) {
            T key = data.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(data.get(j), key) > 0) {
                data.set(j + 1, data.get(j));
                j--;
            }
            data.set(j + 1, key);
        }
    }
}
