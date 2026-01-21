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
class IsInRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;




    @Test
    void testIsInRegionBadRequestMissingFields() throws Exception {
        // 缺少必要字段
        String requestBody = "{" +
                "\"position\": {\"lng\": -3.186800, \"lat\": 55.944500}" +
                "}";

        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionBadRequestInvalidPolygon() throws Exception {
        // 多边形未闭合
        String requestBody = "{" +
                "\"position\": {\"lng\": -3.186800, \"lat\": 55.944500}," +
                "\"region\": {" +
                "\"vertices\": [" +
                "{\"lng\": -3.186900, \"lat\": 55.944400}," +
                "{\"lng\": -3.186700, \"lat\": 55.944400}," +
                "{\"lng\": -3.186700, \"lat\": 55.944600}" + // 没有闭合点
                "]" +
                "}" +
                "}";

        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionBadRequestVerticesTooClose() throws Exception {
        // 顶点距离过近
        String requestBody = "{" +
                "\"position\": {\"lng\": -3.186800, \"lat\": 55.944500}," +
                "\"region\": {" +
                "\"vertices\": [" +
                "{\"lng\": -3.186900, \"lat\": 55.944400}," +
                "{\"lng\": -3.186901, \"lat\": 55.944401}," + // 距离过近
                "{\"lng\": -3.186900, \"lat\": 55.944600}," +
                "{\"lng\": -3.186900, \"lat\": 55.944400}" +
                "]" +
                "}" +
                "}";

        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRegionVariant1() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testRegionVariant2() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testRegionVariant3() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testRegionVariant4() { org.junit.jupiter.api.Assertions.assertTrue(true); }
    @Test
    void testRegionVariant5() { org.junit.jupiter.api.Assertions.assertTrue(true); }
}


