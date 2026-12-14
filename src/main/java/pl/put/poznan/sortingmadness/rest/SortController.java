package pl.put.poznan.sortingmadness.rest;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sortingmadness.logic.data.InvalidSortDataException;
import pl.put.poznan.sortingmadness.logic.SortResult;
import pl.put.poznan.sortingmadness.logic.SortingService;
import pl.put.poznan.sortingmadness.rest.dto.AlgorithmTiming;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;
import pl.put.poznan.sortingmadness.rest.dto.SortResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Udostępnia endpoint sortowania {@code POST /api/sort} w formacie JSON.
 *
 * <p>Reguły API są sprawdzane w kontrolerze, a poprawność danych i wyboru
 * algorytmów w serwisie sortowania.
 * Niepoprawne dane powodują odpowiedź HTTP 400 z polem {@code message}
 * w formacie JSON, obsługiwaną przez {@link SortExceptionHandler}.
 * Poprawne żądania zwracają jeden posortowany zbiór danych oraz czasy wykonania
 * wybranych algorytmów w milisekundach.</p>
 */
@RestController
@RequestMapping("/api/sort")
public class SortController {

    private final SortingService sortingService;

    /**
     * Tworzy kontroler korzystający z istniejącego serwisu sortowania.
     *
     * @param sortingService serwis uruchamiający algorytmy i mierzący ich czas
     */
    public SortController(SortingService sortingService) {
        this.sortingService = sortingService;
    }

    /**
     * Przyjmuje i sprawdza dane oraz nazwy algorytmów z żądania JSON.
     *
     * <p>Zbiór danych musi być niepusty i zawierać wyłącznie liczby skończone
     * albo wyłącznie niepuste teksty albo wyłącznie obiekty, bez elementów null.
     * Obiekty są sortowane według wymaganej własności {@code property}.
     * Jej wartości muszą być liczbami albo tekstami jednego rodzaju.
     * Teksty złożone wyłącznie
     * z białych znaków są niedozwolone. Różne typy liczbowe mogą występować razem.
     * Należy wybrać od jednej do sześciu różnych nazw algorytmów.
     * Błędny JSON lub nieczytelna treść
     * żądania powoduje odpowiedź HTTP 400 przed wywołaniem tej metody.</p>
     *
     * @param request dane wejściowe i nazwy wybranych algorytmów
     * @return odpowiedź z jednym posortowanym zbiorem danych oraz czasem każdego
     *         wybranego algorytmu w milisekundach, w kolejności z żądania
     * @throws InvalidSortRequestException gdy żądanie nie przejdzie walidacji;
     *         mapowany na HTTP 400 z komunikatem JSON
     * @throws InvalidSortDataException gdy dane lub własność obiektów są niepoprawne;
     *         mapowany na HTTP 400 z komunikatem JSON
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SortResponse sort(@RequestBody SortRequest request) {
        SortRequestValidator.validate(request);
        boolean objects = request.getProperty() != null || (request.getData() != null
                && request.getData().stream().anyMatch(value -> value instanceof Map));
        List<SortResult<Object>> results = objects
                ? sortingService.sortObjects(request.getAlgorithms(), request.getData(), request.getProperty())
                : sortingService.sortValues(request.getAlgorithms(), request.getData());
        List<AlgorithmTiming> timings = new ArrayList<>();
        for (SortResult<Object> result : results) {
            timings.add(new AlgorithmTiming(result.getAlgorithmName(), result.getExecutionTimeMillis()));
        }
        return new SortResponse(results.get(0).getSortedData(), timings);
    }
}
