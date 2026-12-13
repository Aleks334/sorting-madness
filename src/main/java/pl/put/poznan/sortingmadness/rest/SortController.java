package pl.put.poznan.sortingmadness.rest;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pl.put.poznan.sortingmadness.rest.dto.SortRequest;
import pl.put.poznan.sortingmadness.rest.dto.SortResponse;

/**
 * Udostępnia endpoint sortowania {@code POST /api/sort} w formacie JSON.
 *
 * <p>Żądania są sprawdzane przed przekazaniem do mechanizmu sortowania.
 * Niepoprawne dane powodują odpowiedź HTTP 400 z polem {@code message}
 * w formacie JSON, obsługiwaną przez {@link SortExceptionHandler}.
 * Poprawne żądania obecnie powodują odpowiedź HTTP 501, ponieważ integracja
 * z mechanizmem sortowania nie została jeszcze zaimplementowana.</p>
 */
@RestController
@RequestMapping("/api/sort")
public class SortController {

    /**
     * Przyjmuje i sprawdza dane oraz nazwy algorytmów z żądania JSON.
     *
     * <p>Zbiór danych musi być niepusty i zawierać wyłącznie liczby skończone
     * albo wyłącznie niepuste teksty, bez elementów null. Teksty złożone wyłącznie
     * z białych znaków są niedozwolone. Różne typy liczbowe mogą występować razem.
     * Należy wybrać od jednej do
     * sześciu różnych nazw algorytmów. Błędny JSON lub nieczytelna treść
     * żądania powoduje odpowiedź HTTP 400 przed wywołaniem tej metody.</p>
     *
     * @param request dane wejściowe i nazwy wybranych algorytmów
     * @return docelowo odpowiedź z jednym posortowanym zbiorem danych oraz czasem
     *         każdego wybranego algorytmu; obecnie metoda zawsze zgłasza wyjątek,
     *         dopóki integracja nie zostanie ukończona
     * @throws InvalidSortRequestException gdy żądanie nie przejdzie walidacji;
     *         mapowany na HTTP 400 z komunikatem JSON
     * @throws ResponseStatusException z kodem HTTP 501 dla poprawnego żądania,
     *         dopóki integracja z mechanizmem sortowania nie zostanie ukończona
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SortResponse sort(@RequestBody SortRequest request) {
        SortRequestValidator.validate(request);
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Sorting service is not integrated yet");
    }
}
