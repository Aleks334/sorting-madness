package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania przez wybieranie (Selection Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora,
 * w każdym kroku wybierając najmniejszy element z nieposortowanej części listy
 * i zamieniając go z bieżącą pozycją (złożoność {@code O(n^2)}, pamięć {@code O(1)},
 * niestabilny).</p>
 */
@Component
public class SelectionSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "selection"}
     */
    @Override
    public String getName() {
        return "selection";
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
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (comparator.compare(data.get(j), data.get(minIndex)) < 0) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                T temp = data.get(i);
                data.set(i, data.get(minIndex));
                data.set(minIndex, temp);
            }
        }
    }
}
