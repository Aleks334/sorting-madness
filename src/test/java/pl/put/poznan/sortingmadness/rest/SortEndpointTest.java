package pl.put.poznan.sortingmadness.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pl.put.poznan.sortingmadness.app.SortingMadnessApplication;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SortingMadnessApplication.class)
@AutoConfigureMockMvc
class SortEndpointTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void postmanExamplesMatchTheApplicationEndpoint() throws Exception {
        JsonNode collection = mapper.readTree(Paths.get(
                "postman", "SortingMadness.postman_collection.json").toFile());
        int requests = 0;
        int validRequests = 0;
        int invalidRequests = 0;
        for (JsonNode folder : collection.get("item")) {
            for (JsonNode example : folder.get("item")) {
                String name = example.get("name").asText();
                JsonNode request = example.get("request");
                JsonNode expected = example.get("response").get(0);
                assertEquals("POST", request.get("method").asText(), name);
                assertEquals("{{baseUrl}}/api/sort", request.get("url").get("raw").asText(), name);
                MvcResult result = mvc.perform(post("/api/sort")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.get("body").get("raw").asText())).andReturn();

                int expectedStatus = expected.get("code").asInt();
                assertEquals(expectedStatus, result.getResponse().getStatus(), name);
                if (expectedStatus == 400) {
                    invalidRequests++;
                    assertTrue(MediaType.APPLICATION_JSON.isCompatibleWith(
                            MediaType.parseMediaType(result.getResponse().getContentType())), name);
                    assertEquals(mapper.readTree(expected.get("body").asText()),
                            mapper.readTree(result.getResponse().getContentAsString()), name);
                } else {
                    assertEquals(501, expectedStatus, name);
                    validRequests++;
                }
                requests++;
            }
        }
        assertEquals(22, requests);
        assertEquals(4, validRequests);
        assertEquals(18, invalidRequests);
    }

    @Test
    void rejectsGetInsteadOfPost() throws Exception {
        mvc.perform(get("/api/sort")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void rejectsNonJsonContentType() throws Exception {
        mvc.perform(post("/api/sort").contentType(MediaType.TEXT_PLAIN)
                .content("{\"data\":[1],\"algorithms\":[\"bubble\"]}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void rejectsIncompatibleAcceptHeader() throws Exception {
        mvc.perform(post("/api/sort").contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_PLAIN)
                .content("{\"data\":[1],\"algorithms\":[\"bubble\"]}"))
                .andExpect(status().isNotAcceptable());
    }
}
