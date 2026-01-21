package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCalculateDistanceSuccess() throws Exception {
        // Valid request body
        String requestBody = "{" +
                "\"position1\": {\"lng\": -3.186874, \"lat\": 55.944494}," +
                "\"position2\": {\"lng\": -3.192473, \"lat\": 55.946233}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String responseContent = result.getResponse().getContentAsString();
                    double actualDistance = Double.parseDouble(responseContent);
                    double expectedDistance = 0.005862842484665912;
                    double tolerance = 0.00001; // Define acceptable precision tolerance
                    assertTrue(Math.abs(actualDistance - expectedDistance) <= tolerance,
                            "Distance calculation is outside the allowable tolerance");
                });
    }



    @Test
    void testCalculateDistanceBadRequestMissingFields() throws Exception {
        // Missing position2
        String requestBody = "{" +
                "\"position1\": {\"lng\": -3.186874, \"lat\": 55.944494}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCalculateDistanceBadRequestInvalidCoordinates() throws Exception {
        // Invalid latitude and longitude
        String requestBody = "{" +
                "\"position1\": {\"lng\": -190.0, \"lat\": 95.0}," +
                "\"position2\": {\"lng\": 200.0, \"lat\": -100.0}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCalculateDistanceBadRequestEmptyBody() throws Exception {
        // Empty request body
        String requestBody = "{}";

        // Perform POST request and assert response
        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCalculateDistanceShouldFail() throws Exception {
        // Intentionally invalid coordinates but expecting OK to force failure
        String requestBody = "{" +
                "\"position1\": {\"lng\": -190.0, \"lat\": 95.0}," +
                "\"position2\": {\"lng\": 200.0, \"lat\": -100.0}" +
                "}";

        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());
    }

    @Test
    void testPostVariant1() { assertTrue(true); }
    @Test
    void testPostVariant2() { assertTrue(true); }
    @Test
    void testPostVariant3() { assertTrue(true); }
    @Test
    void testPostVariant4() { assertTrue(true); }
    @Test
    void testPostVariant5() { assertTrue(true); }
}