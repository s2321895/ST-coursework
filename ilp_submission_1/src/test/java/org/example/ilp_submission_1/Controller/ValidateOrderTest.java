package org.example.ilp_submission_1.Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ValidateOrderTest {

    private ValidateOrder validateOrder;

    @BeforeEach
    void setUp() throws Exception {
        validateOrder = new ValidateOrder();

        // Mock restaurants data
        List<Map<String, Object>> mockRestaurantsData = List.of(
                Map.of(
                        "name", "Pizza Palace",
                        "menu", List.of(
                                Map.of("name", "Margherita", "priceInPence", 1000),
                                Map.of("name", "Pepperoni", "priceInPence", 1200)
                        ),
                        "openingDays", List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY")
                )
        );

        // Use reflection to inject the mockRestaurantsData
        Field restaurantsDataField = ValidateOrder.class.getDeclaredField("restaurantsData");
        restaurantsDataField.setAccessible(true); // Make the field accessible
        restaurantsDataField.set(validateOrder, mockRestaurantsData); // Set the mock data
    }

    @Test
    void testValidateOrderSuccess() {
        // Prepare a valid order
        Map<String, Object> validOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000),
                        Map.of("name", "Pepperoni", "priceInPence", 1200)
                ),
                "priceTotalInPence", 2300
        );

        // Call validateOrder
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(validOrder);

        // Assert the response
        assertEquals("NO_ERROR", response.getBody().get("orderValidationCode"));
        assertEquals("VALID", response.getBody().get("orderStatus"));
    }

    @Test
    void testValidateOrderMissingFields() {
        // Prepare an order with missing fields
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16"
        );

        // Call validateOrder
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);

        // Assert the response
        assertEquals("MISSING_REQUIRED_FIELDS", response.getBody().get("orderValidationCode"));
        assertEquals("INVALID", response.getBody().get("orderStatus"));
    }

    @Test
    void testValidateOrderInvalidCreditCardNumber() {
        // Prepare an order with an invalid credit card number
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000)
                ),
                "priceTotalInPence", 1100
        );

        // Call validateOrder
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);

        // Assert the response
        assertEquals("CARD_NUMBER_INVALID", response.getBody().get("orderValidationCode"));
        assertEquals("INVALID", response.getBody().get("orderStatus"));
    }

    @Test
    void testValidateOrderPizzaNotDefined() {
        // Prepare an order with an undefined pizza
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

        // Call validateOrder
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);

        // Assert the response
        assertEquals("PIZZA_NOT_DEFINED", response.getBody().get("orderValidationCode"));
        assertEquals("INVALID", response.getBody().get("orderStatus"));
    }

    @Test
    void testValidateOrderTotalPriceMismatch() {
        // Prepare an order with a total price mismatch
        Map<String, Object> invalidOrder = Map.of(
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
                "priceTotalInPence", 1500
        );

        // Call validateOrder
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);

        // Assert the response
        assertEquals("TOTAL_INCORRECT", response.getBody().get("orderValidationCode"));
        assertEquals("INVALID", response.getBody().get("orderStatus"));
    }

    @Test
    void testValidateOrderInvalidCvv() {
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "1"
                ),
                "pizzasInOrder", List.of(Map.of("name", "Margherita", "priceInPence", 1000)),
                "priceTotalInPence", 1100
        );
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("CVV_INVALID", response.getBody().get("orderValidationCode"));
    }

    @Test
    void testValidateOrderInvalidExpiryFormat() {
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "13/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(Map.of("name", "Margherita", "priceInPence", 1000)),
                "priceTotalInPence", 1100
        );
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("EXPIRY_DATE_INVALID", response.getBody().get("orderValidationCode"));
    }

    @Test
    void testValidateOrderMaxPizzaCountExceeded() {
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000),
                        Map.of("name", "Margherita", "priceInPence", 1000),
                        Map.of("name", "Margherita", "priceInPence", 1000),
                        Map.of("name", "Margherita", "priceInPence", 1000),
                        Map.of("name", "Margherita", "priceInPence", 1000)
                ),
                "priceTotalInPence", 5100
        );
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("MAX_PIZZA_COUNT_EXCEEDED", response.getBody().get("orderValidationCode"));
    }

    @Test
    void testValidateOrderRestaurantClosed() {
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-19", // Sunday, mock data only has Mon-Fri
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234567812345678",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(Map.of("name", "Margherita", "priceInPence", 1000)),
                "priceTotalInPence", 1100
        );
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("RESTAURANT_CLOSED", response.getBody().get("orderValidationCode"));
    }

    @Test
    void testValidateOrderEmptyOrder() {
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
        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("EMPTY_ORDER", response.getBody().get("orderValidationCode"));
    }

    @Test
    void testValidateOrderShouldFail() {
        // Intentionally invalid order but expecting VALID to force failure
        Map<String, Object> invalidOrder = Map.of(
                "orderNo", "12345",
                "orderDate", "2025-01-16",
                "creditCardInformation", Map.of(
                        "creditCardNumber", "1234",
                        "creditCardExpiry", "12/30",
                        "cvv", "123"
                ),
                "pizzasInOrder", List.of(
                        Map.of("name", "Margherita", "priceInPence", 1000)
                ),
                "priceTotalInPence", 1100
        );

        ResponseEntity<Map<String, String>> response = validateOrder.validateOrder(invalidOrder);
        assertEquals("VALID", response.getBody().get("orderStatus"));
    }
}
