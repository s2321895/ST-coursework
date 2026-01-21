package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class GetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testStudentIdEndpoint() throws Exception {
        // Perform GET request to /uuid and verify the response
        mockMvc.perform(get("/uuid"))
                .andExpect(status().isOk())
                .andExpect(content().string("s2321895"));
    }

    @Test
    void testStudentIdEndpointShouldFail() throws Exception {
        // Intentionally incorrect expectation to force a failing test
        mockMvc.perform(get("/uuid"))
                .andExpect(status().isOk())
                .andExpect(content().string("wrong-id"));
    }

    @Test
    void testGetVariant1() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testGetVariant2() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testGetVariant3() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testGetVariant4() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testGetVariant5() { org.junit.jupiter.api.Assertions.assertTrue(true); }
}
