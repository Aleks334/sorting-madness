package pl.put.poznan.sortingmadness.rest;

import org.junit.jupiter.api.Test;
import pl.put.poznan.sortingmadness.logic.data.InvalidObjectDataException;
import pl.put.poznan.sortingmadness.logic.data.InvalidSortDataException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortExceptionHandlerTest {

    private final SortExceptionHandler handler = new SortExceptionHandler();

    @Test
    void returnsValidationMessageWithoutAdditionalFields() {
        Map<String, String> response = handler.handleInvalidRequest(
                new InvalidSortRequestException("Data must not be empty"));

        assertEquals(Map.of("message", "Data must not be empty"), response);
    }

    @Test
    void returnsDomainValidationMessagesForObjectsAndValues() {
        assertEquals(Map.of("message", "Missing property"),
                handler.handleInvalidSortData(new InvalidObjectDataException("Missing property")));
        assertEquals(Map.of("message", "Mixed types"),
                handler.handleInvalidSortData(new InvalidSortDataException("Mixed types")));
    }

    @Test
    void returnsGenericMessageForUnreadableBodyWithoutExposingParserDetails() {
        HttpInputMessage input = new HttpInputMessage() {
            @Override
            public InputStream getBody() {
                return new ByteArrayInputStream(new byte[0]);
            }

            @Override
            public HttpHeaders getHeaders() {
                return new HttpHeaders();
            }
        };

        Map<String, String> response = handler.handleUnreadableRequest(
                new HttpMessageNotReadableException("Internal parser details", input));

        assertEquals(Map.of("message", "Request must be valid JSON with data and algorithms arrays"),
                response);
    }
}
