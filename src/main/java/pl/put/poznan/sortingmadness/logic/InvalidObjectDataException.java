package pl.put.poznan.sortingmadness.logic;

/**
 * Zgłaszany, gdy lista obiektów do posortowania albo nazwa własności, według której
 * mają być sortowane, jest niepoprawna (np. pusty zbiór, brak własności w obiekcie,
 * mieszanie liczb z tekstami).
 *
 * <p>Dziedziczy po {@link IllegalArgumentException}, tak jak {@link UnknownAlgorithmException},
 * więc warstwa REST może zamienić go na odpowiedź HTTP 400, a komunikat z
 * {@link #getMessage()} nadaje się do pokazania użytkownikowi.</p>
 */
public class InvalidObjectDataException extends IllegalArgumentException {

    public InvalidObjectDataException(String message) {
        super(message);
    }
}
