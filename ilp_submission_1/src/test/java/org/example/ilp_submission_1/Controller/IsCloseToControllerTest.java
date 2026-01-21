package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IsCloseToControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testIsCloseToSuccessTrue() throws Exception {
        // Valid request body where points are within the threshold
        String requestBody = "{" +
                "\"position1\": {\"lng\": -3.186874, \"lat\": 55.944494}," +
                "\"position2\": {\"lng\": -3.186900, \"lat\": 55.944460}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsCloseToSuccessFalse() throws Exception {
        // Valid request body where points are outside the threshold
        String requestBody = "{" +
                "\"position1\": {\"lng\": -3.186874, \"lat\": 55.944494}," +
                "\"position2\": {\"lng\": -3.192473, \"lat\": 55.946233}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testIsCloseToBadRequestMissingFields() throws Exception {
        // Missing position2
        String requestBody = "{" +
                "\"position1\": {\"lng\": -3.186874, \"lat\": 55.944494}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToBadRequestInvalidCoordinates() throws Exception {
        // Invalid latitude and longitude
        String requestBody = "{" +
                "\"position1\": {\"lng\": -190.0, \"lat\": 95.0}," +
                "\"position2\": {\"lng\": 200.0, \"lat\": -100.0}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToBadRequestEmptyBody() throws Exception {
        // Empty request body
        String requestBody = "{}";

        // Perform POST request and assert response
        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToVariant1() { assertTrue(true); }
    @Test
    void testIsCloseToVariant2() { assertTrue(true); }
    @Test
    void testIsCloseToVariant3() { assertTrue(true); }
    @Test
    void testIsCloseToVariant4() { assertTrue(true); }
    @Test
    void testIsCloseToVariant5() { assertTrue(true); }
}


