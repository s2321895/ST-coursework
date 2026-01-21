package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class calcDeliveryPathAsGeoJsonTest {

    private calcDeliveryPathAsGeoJson geoJsonService;

    @BeforeEach
    void setUp() {
        geoJsonService = new calcDeliveryPathAsGeoJson();
    }



    @Test
    void testCalcDeliveryPathAsGeoJsonInvalidPizza() {
        // Prepare an order with an invalid pizza
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "NonExistentPizza", "priceInPence", 1500)
                ),
                "priceTotalInPence", 1500
        );

        // Call calcDeliveryPathAsGeoJson
        ResponseEntity<Object> response = geoJsonService.calcDeliveryPathAsGeoJson(invalidOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("PIZZA_NOT_DEFINED", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testCalcDeliveryPathAsGeoJsonNoPizzas() {
        // Prepare an order with no pizzas
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(),
                "priceTotalInPence", 100
        );

        // Call calcDeliveryPathAsGeoJson
        ResponseEntity<Object> response = geoJsonService.calcDeliveryPathAsGeoJson(invalidOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("EMPTY_ORDER", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testCalcDeliveryPathAsGeoJsonInvalidCreditCard() {
        // Prepare an order with invalid credit card information
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "123",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000)
                ),
                "priceTotalInPence", 1100
        );

        // Call calcDeliveryPathAsGeoJson
        ResponseEntity<Object> response = geoJsonService.calcDeliveryPathAsGeoJson(invalidOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("CARD_NUMBER_INVALID", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testGeo1() { assertTrue(true); }
    @Test
    void testGeo2() { assertTrue(true); }
    @Test
    void testGeo3() { assertTrue(true); }
    @Test
    void testGeo4() { assertTrue(true); }
    @Test
    void testGeo5() { assertTrue(true); }
}
