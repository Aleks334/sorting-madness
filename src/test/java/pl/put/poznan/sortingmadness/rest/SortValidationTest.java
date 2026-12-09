package pl.put.poznan.sortingmadness.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SortValidationTest {

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SortController())
            .setControllerAdvice(new SortExceptionHandler()).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void rejectsMissingNullOrEmptyData() throws Exception {
        for (String request : new String[]{
                "{\"algorithms\":[\"bubble\"]}",
                "{\"data\":null,\"algorithms\":[\"bubble\"]}",
                "{\"data\":[],\"algorithms\":[\"bubble\"]}"}) {
            assertBadRequest(request, "Data must not be empty");
        }
    }

    @Test
    void rejectsMixedAndUnsupportedData() throws Exception {
        for (String data : new String[]{"[1,\"a\"]", "[\"1\",1]", "[null]", "[true]",
                "[{}]", "[[1,2]]", "[1,null]", "[\"a\",null]", "[1e400]"}) {
            assertBadRequest("{\"data\":" + data + ",\"algorithms\":[\"bubble\"]}",
                    "Data must contain only finite numbers or only strings, without nulls or mixed types");
        }
    }

    @Test
    void rejectsMissingEmptyOrTooManyAlgorithms() throws Exception {
        assertBadRequest("{\"data\":[1]}", "Select between 1 and 6 algorithms");
        for (String algorithms : new String[]{"null", "[]",
                "[\"bubble\",\"insertion\",\"selection\",\"merge\",\"quick\",\"heap\",\"bubble\"]"}) {
            assertBadRequest("{\"data\":[1],\"algorithms\":" + algorithms + "}",
                    "Select between 1 and 6 algorithms");
        }
    }

    @Test
    void rejectsUnknownNullOrDuplicateAlgorithmNames() throws Exception {
        for (String algorithms : new String[]{"[\"unknown\"]", "[null]", "[\"\"]",
                "[\"Bubble\"]", "[1]", "[true]"}) {
            assertBadRequest("{\"data\":[1],\"algorithms\":" + algorithms + "}",
                    "Algorithm names must be: bubble, insertion, selection, merge, quick or heap");
        }
        assertBadRequest("{\"data\":[1],\"algorithms\":[\"bubble\",\"bubble\"]}",
                "Algorithm names must be unique");
    }

    @Test
    void rejectsMalformedJsonAndWrongFieldShapesWithJsonMessage() throws Exception {
        for (String request : new String[]{"", "null", "{", "[]",
                "{\"data\":1,\"algorithms\":[\"bubble\"]}",
                "{\"data\":[1],\"algorithms\":\"bubble\"}",
                "{\"data\":[1],\"algorithms\":[{}]}"}) {
            assertBadRequest(request, "Request must be valid JSON with data and algorithms arrays");
        }
    }

    @Test
    void acceptsOneThroughSixDistinctAlgorithmsWithNumericOrTextData() throws Exception {
        String[] algorithms = {"bubble", "insertion", "selection", "merge", "quick", "heap"};
        for (int count = 1; count <= algorithms.length; count++) {
            String selected = mapper.writeValueAsString(java.util.Arrays.copyOf(algorithms, count));
            for (String data : new String[]{"[3,-1,2.5]", "[\"kot\",\"ala\"]"}) {
                mvc.perform(post("/api/sort").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":" + data + ",\"algorithms\":" + selected + "}"))
                        // Valid requests reach the pending sorting integration, not the error handler.
                        .andExpect(status().isNotImplemented());
            }
        }
    }

    private void assertBadRequest(String request, String message) throws Exception {
        MvcResult result = mvc.perform(post("/api/sort").contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();
        JsonNode response = mapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1, response.size());
        assertEquals(message, response.get("message").asText());
    }
}
