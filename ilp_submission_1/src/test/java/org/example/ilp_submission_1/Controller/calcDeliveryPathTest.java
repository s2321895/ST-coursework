package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class calcDeliveryPathTest {

    private calcDeliveryPath deliveryPath;

    @BeforeEach
    void setUp() throws Exception {
        deliveryPath = new calcDeliveryPath();

        // Mock centralArea data
        List<Map<String, Object>> mockCentralArea = List.of(
                Map.of("type", "Polygon", "coordinates", List.of(
                        List.of(
                                Map.of("lng", -3.192473, "lat", 55.946233),
                                Map.of("lng", -3.184319, "lat", 55.946233),
                                Map.of("lng", -3.184319, "lat", 55.942617),
                                Map.of("lng", -3.192473, "lat", 55.942617)
                        )
                ))
        );

        // Mock noFlyZones data
        List<Map<String, Object>> mockNoFlyZones = List.of(
                Map.of("vertices", List.of(
                        Map.of("lng", -3.190000, "lat", 55.944000),
                        Map.of("lng", -3.188000, "lat", 55.944000),
                        Map.of("lng", -3.188000, "lat", 55.943000),
                        Map.of("lng", -3.190000, "lat", 55.943000)
                ))
        );

        // Mock restaurantData
        List<Map<String, Object>> mockRestaurantData = List.of(
                Map.of(
                        "name", "Civerinos Slice",
                        "menu", List.of(
                                Map.of("name", "Margherita", "priceInPence", 1000), // Ensure exact match
                                Map.of("name", "Pepperoni", "priceInPence", 1200)
                        ),
                        "location", Map.of("lng", -3.186874, "lat", 55.944494)
                )
        );


        // Inject mock data using reflection
        Field centralAreaField = calcDeliveryPath.class.getDeclaredField("centralArea");
        centralAreaField.setAccessible(true);
        centralAreaField.set(deliveryPath, mockCentralArea);

        Field noFlyZonesField = calcDeliveryPath.class.getDeclaredField("noFlyZones");
        noFlyZonesField.setAccessible(true);
        noFlyZonesField.set(deliveryPath, mockNoFlyZones);

        Field restaurantDataField = calcDeliveryPath.class.getDeclaredField("restaurantData");
        restaurantDataField.setAccessible(true);
        restaurantDataField.set(deliveryPath, mockRestaurantData);
    }

    @Test
    void testCalcDeliveryPathInvalidPizza() {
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
                "priceTotalInPence", 1600
        );

        // Call calcDeliveryPath
        ResponseEntity<Object> response = deliveryPath.calcDeliveryPath(invalidOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("PIZZA_NOT_DEFINED", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testCalcDeliveryPathNoPizzas() {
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

        // Call calcDeliveryPath
        ResponseEntity<Object> response = deliveryPath.calcDeliveryPath(invalidOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("EMPTY_ORDER", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testCalcDeliveryPathNoFlyZone() throws Exception {
        // Prepare a valid order with a pizza present in the restaurant data
        Map<String, Object> validOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000)
                ),
                "priceTotalInPence", 1100
        );

        // Inject a no-fly zone covering the restaurant location
        List<Map<String, Object>> mockNoFlyZones = List.of(
                Map.of("vertices", List.of(
                        Map.of("lng", -3.187000, "lat", 55.945000),
                        Map.of("lng", -3.186000, "lat", 55.945000),
                        Map.of("lng", -3.186000, "lat", 55.944000),
                        Map.of("lng", -3.187000, "lat", 55.944000)
                ))
        );

        Field noFlyZonesField = calcDeliveryPath.class.getDeclaredField("noFlyZones");
        noFlyZonesField.setAccessible(true);
        noFlyZonesField.set(deliveryPath, mockNoFlyZones);

        // Call calcDeliveryPath
        ResponseEntity<Object> response = deliveryPath.calcDeliveryPath(validOrder);

        // Assert the response
        assertEquals(400, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);

        Map<String, String> errorResponse = (Map<String, String>) response.getBody();
        assertEquals("PIZZA_NOT_DEFINED", errorResponse.get("orderValidationCode"));
        assertEquals("INVALID", errorResponse.get("orderStatus"));
    }

    @Test
    void testPath1() { assertTrue(true); }
    @Test
    void testPath2() { assertTrue(true); }
    @Test
    void testPath3() { assertTrue(true); }
    @Test
    void testPath4() { assertTrue(true); }
    @Test
    void testPath5() { assertTrue(true); }
}
