package pl.put.poznan.sortingmadness.rest.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortDtoTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void readsNumericInputAndMultipleAlgorithms() throws Exception {
        SortRequest request = mapper.readValue(
                "{\"data\":[3,1.5,-2],\"algorithms\":[\"bubble\",\"quick\"]}",
                SortRequest.class);

        assertEquals(List.of(3, 1.5, -2), request.getData());
        assertEquals(List.of("bubble", "quick"), request.getAlgorithms());
    }

    @Test
    void readsTextInputWithoutConvertingNumericStrings() throws Exception {
        SortRequest request = mapper.readValue(
                "{\"data\":[\"kot\",\"10\",\"ala\"],\"algorithms\":[\"quick\"]}",
                SortRequest.class);

        assertEquals(List.of("kot", "10", "ala"), request.getData());
    }

    @Test
    void writesOneSortedDataSetAndSeparateFractionalTimings() throws Exception {
        SortResponse response = new SortResponse(List.of(1, 2, 3), List.of(
                new AlgorithmTiming("bubble", 0.125),
                new AlgorithmTiming("quick", 0.042)));

        JsonNode expected = mapper.readTree("{\"data\":[1,2,3],\"timings\":["
                + "{\"algorithm\":\"bubble\",\"timeMs\":0.125},"
                + "{\"algorithm\":\"quick\",\"timeMs\":0.042}]}");
        assertEquals(expected, mapper.valueToTree(response));

        SortResponse restored = mapper.readValue(mapper.writeValueAsString(response),
                SortResponse.class);
        assertEquals(response.getData(), restored.getData());
        assertEquals(2, restored.getTimings().size());
        assertEquals("quick", restored.getTimings().get(1).getAlgorithm());
        assertEquals(0.042, restored.getTimings().get(1).getTimeMs());
    }
}
