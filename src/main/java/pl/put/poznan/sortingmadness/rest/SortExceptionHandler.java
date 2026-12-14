package pl.put.poznan.sortingmadness.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.put.poznan.sortingmadness.logic.data.InvalidSortDataException;

import java.util.Collections;
import java.util.Map;

@RestControllerAdvice(assignableTypes = SortController.class)
public class SortExceptionHandler {

    @ExceptionHandler(InvalidSortRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidRequest(InvalidSortRequestException exception) {
        return Collections.singletonMap("message", exception.getMessage());
    }

    @ExceptionHandler(InvalidSortDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidSortData(InvalidSortDataException exception) {
        return Collections.singletonMap("message", exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleUnreadableRequest(HttpMessageNotReadableException exception) {
        return Collections.singletonMap("message",
                "Request must be valid JSON with data and algorithms arrays");
    }
}
