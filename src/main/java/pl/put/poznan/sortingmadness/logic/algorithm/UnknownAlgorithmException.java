package pl.put.poznan.sortingmadness.logic.algorithm;

/** Zgłaszany, gdy w rejestrze nie ma algorytmu o podanej nazwie. */
public class UnknownAlgorithmException extends IllegalArgumentException {

    public UnknownAlgorithmException(String name) {
        super("Unknown sorting algorithm: " + name);
    }
}
