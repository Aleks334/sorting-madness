package pl.put.poznan.sortingmadness.logic.data;

/**
 * Zgłaszany, gdy dane do posortowania są niepoprawne (np. pusty zbiór, wartość {@code null},
 * mieszanie liczb z tekstami, nieobsługiwany typ wartości).
 *
 * <p>Jest wspólną klasą bazową dla błędów walidacji danych wejściowych - zarówno prostych
 * zbiorów wartości, jak i list obiektów ({@link InvalidObjectDataException}). Dziedziczy po
 * {@link IllegalArgumentException}, tak jak
 * {@link pl.put.poznan.sortingmadness.logic.algorithm.UnknownAlgorithmException}, więc warstwa
 * REST może zamienić go na odpowiedź HTTP 400, a komunikat z {@link #getMessage()} nadaje się
 * do pokazania użytkownikowi.</p>
 */
public class InvalidSortDataException extends IllegalArgumentException {

    public InvalidSortDataException(String message) {
        super(message);
    }
}
