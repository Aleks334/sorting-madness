package pl.put.poznan.sortingmadness.logic.algorithm;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.stereotype.Component;

/**
 * Rejestr strategii sortowania - wybiera algorytm po nazwie w czasie działania.
 *
 * <p>Spring wstrzykuje do konstruktora wszystkie beany {@link SortingAlgorithm},
 * więc dodanie nowego algorytmu nie wymaga zmian w tej klasie.</p>
 */
@Component
public class SortingAlgorithmRegistry {

    private final Map<String, SortingAlgorithm> algorithmsByName;

    /**
     * Tworzy rejestr z podanych strategii.
     *
     * @param algorithms wszystkie dostępne algorytmy
     * @throws IllegalStateException gdy nazwa algorytmu jest pusta lub się powtarza
     */
    public SortingAlgorithmRegistry(List<SortingAlgorithm> algorithms) {
        Map<String, SortingAlgorithm> byName = new HashMap<>();
        for (SortingAlgorithm algorithm : algorithms) {
            String name = algorithm.getName();

            if (name == null || name.isBlank()) {
                throw new IllegalStateException(
                        "Sorting algorithm " + algorithm.getClass().getName() + " has no name");
            }

            SortingAlgorithm previous = byName.putIfAbsent(name, algorithm);

            if (previous != null) {
                throw new IllegalStateException("Duplicate sorting algorithm name '" + name + "': "
                        + previous.getClass().getName() + " and " + algorithm.getClass().getName());
            }
        }

        this.algorithmsByName = Collections.unmodifiableMap(byName);
    }

    /**
     * Zwraca algorytm o podanej nazwie (wielkość liter ma znaczenie).
     *
     * @param name nazwa algorytmu z żądania, np. {@code "bubble"}
     * @return strategia sortowania
     * @throws UnknownAlgorithmException gdy nie ma algorytmu o tej nazwie
     */
    public SortingAlgorithm get(String name) {
        SortingAlgorithm algorithm = name == null ? null : algorithmsByName.get(name);
        
        if (algorithm == null) {
            throw new UnknownAlgorithmException(name);
        }
        
        return algorithm;
    }

    public boolean contains(String name) {
        return name != null && algorithmsByName.containsKey(name);
    }

    public Set<String> getAvailableNames() {
        return Collections.unmodifiableSet(new TreeSet<>(algorithmsByName.keySet()));
    }
}
