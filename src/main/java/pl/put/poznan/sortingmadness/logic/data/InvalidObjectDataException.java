package pl.put.poznan.sortingmadness.logic.data;

/**
 * Zgłaszany, gdy lista obiektów do posortowania albo nazwa własności, według której
 * mają być sortowane, jest niepoprawna (np. pusty zbiór, brak własności w obiekcie,
 * mieszanie liczb z tekstami).
 *
 * <p>Dziedziczy po {@link InvalidSortDataException}, więc warstwa REST obsługuje go tak
 * samo jak inne błędy danych wejściowych (HTTP 400), a komunikat z {@link #getMessage()}
 * nadaje się do pokazania użytkownikowi.</p>
 */
public class InvalidObjectDataException extends InvalidSortDataException {

    public InvalidObjectDataException(String message) {
        super(message);
    }
}
