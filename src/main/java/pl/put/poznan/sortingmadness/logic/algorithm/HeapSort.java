package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania przez kopcowanie (Heap Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora,
 * budując kopiec maksymalny i kolejno przenosząc największy element na koniec
 * nieposortowanej części listy (złożoność {@code O(n log n)} w każdym przypadku,
 * pamięć {@code O(1)}, niestabilny).</p>
 */
@Component
public class HeapSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "heap"}
     */
    @Override
    public String getName() {
        return "heap";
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
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(data, i, n, comparator);
        }

        for (int end = n - 1; end > 0; end--) {
            swap(data, 0, end);
            siftDown(data, 0, end, comparator);
        }
    }

    private static <T> void siftDown(
            List<T> data, int root, int heapSize, Comparator<? super T> comparator) {
        int current = root;
        while (true) {
            int left = 2 * current + 1;
            if (left >= heapSize) {
                break;
            }

            int largest = left;
            int right = left + 1;
            if (right < heapSize && comparator.compare(data.get(right), data.get(left)) > 0) {
                largest = right;
            }

            if (comparator.compare(data.get(largest), data.get(current)) <= 0) {
                break;
            }

            swap(data, current, largest);
            current = largest;
        }
    }

    private static <T> void swap(List<T> data, int i, int j) {
        T temp = data.get(i);
        data.set(i, data.get(j));
        data.set(j, temp);
    }
}
