package pl.put.poznan.sortingmadness.rest;

public class InvalidSortRequestException extends RuntimeException {

    public InvalidSortRequestException(String message) {
        super(message);
    }
}
