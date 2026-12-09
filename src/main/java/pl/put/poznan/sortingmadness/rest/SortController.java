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

@RestController
@RequestMapping("/api/sort")
public class SortController {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SortResponse sort(@RequestBody SortRequest request) {
        SortRequestValidator.validate(request);
        // TODO: Delegate to the sorting service once its API is available.
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Sorting service is not integrated yet");
    }
}
