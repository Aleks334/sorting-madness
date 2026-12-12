package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongSupplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Uruchamia wybrane algorytmy sortowania na tych samych danych i mierzy czas każdego z nich.
 *
 * <p>Każdy algorytm dostaje własną kopię danych wejściowych, więc wszystkie sortują
 * identyczne, nieposortowane dane, a lista przekazana przez wywołującego nie jest modyfikowana.
 * Kopiowanie odbywa się poza mierzonym odcinkiem.</p>
 *
 * <p>Pomiar to pojedynczy czas zegarowy ({@link System#nanoTime()}) bez rozgrzewki JIT,
 * więc jest orientacyjny - nadaje się do porównania algorytmów w obrębie jednego wywołania,
 * a nie jako dokładny benchmark.</p>
 */
@Service
public class SortingService {

    private final SortingAlgorithmRegistry registry;
    private final LongSupplier nanoTime;

    /**
     * Tworzy serwis mierzący czas zegarem systemowym.
     *
     * @param registry rejestr dostępnych algorytmów
     */
    @Autowired
    public SortingService(SortingAlgorithmRegistry registry) {
        this(registry, System::nanoTime);
    }

    /**
     * Tworzy serwis z własnym źródłem czasu (w testach).
     *
     * @param registry rejestr dostępnych algorytmów
     * @param nanoTime źródło bieżącego czasu w nanosekundach
     */
    SortingService(SortingAlgorithmRegistry registry, LongSupplier nanoTime) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime must not be null");
    }

    /**
     * Sortuje dane każdym z podanych algorytmów i mierzy czas wykonania.
     *
     * <p>Wszystkie nazwy są sprawdzane przed rozpoczęciem sortowania - przy nieznanej
     * lub powtórzonej nazwie żaden algorytm nie zostaje uruchomiony.</p>
     *
     * @param algorithmNames nazwy algorytmów bez powtórzeń, np. {@code ["bubble", "quick"]}
     * @param data dane do posortowania (nie są modyfikowane)
     * @param comparator określa kolejność elementów
     * @param <T> typ elementów listy
     * @return wyniki w kolejności podanych nazw
     * @throws IllegalArgumentException gdy lista nazw jest {@code null}, pusta lub zawiera powtórzenia
     * @throws UnknownAlgorithmException gdy którakolwiek nazwa nie istnieje w rejestrze
     * @throws NullPointerException gdy {@code data} lub {@code comparator} jest {@code null}
     */
    public <T> List<SortResult<T>> sort(
            List<String> algorithmNames, List<T> data, Comparator<? super T> comparator) {
        if (algorithmNames == null || algorithmNames.isEmpty()) {
            throw new IllegalArgumentException("At least one sorting algorithm must be selected");
        }
        Objects.requireNonNull(data, "data must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");

        Set<String> seenNames = new HashSet<>();
        List<SortingAlgorithm> algorithms = new ArrayList<>(algorithmNames.size());
        for (String name : algorithmNames) {
            if (!seenNames.add(name)) {
                throw new IllegalArgumentException("Duplicate sorting algorithm name: " + name);
            }
            algorithms.add(registry.get(name));
        }

        List<SortResult<T>> results = new ArrayList<>(algorithms.size());
        for (SortingAlgorithm algorithm : algorithms) {
            results.add(sortTimed(algorithm, data, comparator));
        }
        return results;
    }

    private <T> SortResult<T> sortTimed(
            SortingAlgorithm algorithm, List<T> data, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(data);

        long start = nanoTime.getAsLong();
        algorithm.sort(copy, comparator);
        long end = nanoTime.getAsLong();

        return new SortResult<>(algorithm.getName(), copy, end - start);
    }
}
