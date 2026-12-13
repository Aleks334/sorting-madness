package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania szybkiego (Quick Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora.
 * Wykorzystuje wybór elementu osiowego metodą mediany z trzech, partycjonowanie
 * trójdzielne (odporne na liczne duplikaty) oraz eliminację rekurencji ogonowej
 * dla większej podtablicy, ograniczając głębokość stosu do {@code O(log n)}
 * (złożoność średnia {@code O(n log n)}, niestabilny).</p>
 */
@Component
public class QuickSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "quick"}
     */
    @Override
    public String getName() {
        return "quick";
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

        if (data.size() < 2) {
            return;
        }

        quickSort(data, 0, data.size() - 1, comparator);
    }

    private static <T> void quickSort(
            List<T> data, int low, int high, Comparator<? super T> comparator) {
        while (low < high) {
            int pivotIndex = medianOfThree(data, low, low + (high - low) / 2, high, comparator);
            T pivot = data.get(pivotIndex);

            int lt = low;
            int i = low;
            int gt = high;

            while (i <= gt) {
                int cmp = comparator.compare(data.get(i), pivot);
                if (cmp < 0) {
                    swap(data, lt++, i++);
                } else if (cmp > 0) {
                    swap(data, i, gt--);
                } else {
                    i++;
                }
            }

            if (lt - low < high - gt) {
                quickSort(data, low, lt - 1, comparator);
                low = gt + 1;
            } else {
                quickSort(data, gt + 1, high, comparator);
                high = lt - 1;
            }
        }
    }

    private static <T> int medianOfThree(
            List<T> data, int a, int b, int c, Comparator<? super T> comparator) {
        T va = data.get(a);
        T vb = data.get(b);
        T vc = data.get(c);

        if (comparator.compare(va, vb) < 0) {
            if (comparator.compare(vb, vc) < 0) {
                return b;
            }
            return comparator.compare(va, vc) < 0 ? c : a;
        } else {
            if (comparator.compare(va, vc) < 0) {
                return a;
            }
            return comparator.compare(vb, vc) < 0 ? c : b;
        }
    }

    private static <T> void swap(List<T> data, int i, int j) {
        if (i != j) {
            T temp = data.get(i);
            data.set(i, data.get(j));
            data.set(j, temp);
        }
    }
}
