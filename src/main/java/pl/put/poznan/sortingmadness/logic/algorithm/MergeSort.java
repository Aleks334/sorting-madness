package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania przez scalanie (Merge Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora,
 * dzieląc ją rekurencyjnie na połowy i scalając z użyciem pojedynczego bufora
 * pomocniczego (złożoność {@code O(n log n)} w każdym przypadku, pamięć {@code O(n)},
 * stabilny).</p>
 */
@Component
public class MergeSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "merge"}
     */
    @Override
    public String getName() {
        return "merge";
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
        if (n < 2) {
            return;
        }

        List<T> buffer = new ArrayList<>(data);
        mergeSort(data, buffer, 0, n - 1, comparator);
    }

    private static <T> void mergeSort(
            List<T> data, List<T> buffer, int left, int right, Comparator<? super T> comparator) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;
        mergeSort(data, buffer, left, mid, comparator);
        mergeSort(data, buffer, mid + 1, right, comparator);
        merge(data, buffer, left, mid, right, comparator);
    }

    private static <T> void merge(
            List<T> data, List<T> buffer, int left, int mid, int right, Comparator<? super T> comparator) {
        for (int i = left; i <= right; i++) {
            buffer.set(i, data.get(i));
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (comparator.compare(buffer.get(i), buffer.get(j)) <= 0) {
                data.set(k++, buffer.get(i++));
            } else {
                data.set(k++, buffer.get(j++));
            }
        }

        while (i <= mid) {
            data.set(k++, buffer.get(i++));
        }
    }
}
