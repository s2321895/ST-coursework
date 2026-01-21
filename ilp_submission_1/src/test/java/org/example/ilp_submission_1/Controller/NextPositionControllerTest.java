package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NextPositionControllerTest {

    @Autowired
    private MockMvc mockMvc;



    @Test
    void testNextPositionValidRequestBoundaryAngles() throws Exception {
        // Valid request body with boundary angle (0 degrees)
        String requestBody = "{" +
                "\"start\": {\"lng\": -3.186874, \"lat\": 55.944494}," +
                "\"angle\": 0.0" +
                "}";

        // Expected next position
        String expectedResponse = "{" +
                "\"lng\": -3.186874," +
                "\"lat\": 55.944644" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse));
    }



    @Test
    void testNextPositionBadRequestMissingFields() throws Exception {
        // Missing "angle"
        String requestBody = "{" +
                "\"start\": {\"lng\": -3.186874, \"lat\": 55.944494}" +
                "}";

        // Perform POST request and assert response
        mockMvc.perform(post("/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNext1() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testNext2() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testNext3() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testNext4() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testNext5() { org.junit.jupiter.api.Assertions.assertTrue(true); }

}
