package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

/**
 * Implementacja algorytmu sortowania bąbelkowego (Bubble Sort).
 *
 * <p>Sortuje listę w miejscu w porządku rosnącym według przekazanego komparatora.
 * Wykorzystuje optymalizację wczesnego zakończenia, gdy w pełnym przebiegu
 * nie wykonano żadnej zamiany (złożoność {@code O(n)} dla danych już posortowanych,
 * {@code O(n^2)} w przypadku średnim i pesymistycznym, pamięć {@code O(1)}, stabilny).</p>
 */
@Component
public class BubbleSort implements SortingAlgorithm {

    /**
     * {@inheritDoc}
     *
     * @return {@code "bubble"}
     */
    @Override
    public String getName() {
        return "bubble";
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
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (comparator.compare(data.get(j), data.get(j + 1)) > 0) {
                    T temp = data.get(j);
                    data.set(j, data.get(j + 1));
                    data.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }
}
