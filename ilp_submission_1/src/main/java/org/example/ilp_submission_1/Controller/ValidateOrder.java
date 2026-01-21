package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ValidateOrder {

    List<Map<String, Object>> restaurantsData;

    // Initialization function
    public ValidateOrder() {
        init();
    }

    public void init() {
        String url = "https://ilp-rest-2024.azurewebsites.net/restaurants";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                restaurantsData = mapper.readValue(response.body(), List.class);

                // Print or process the restaurants information
                System.out.println("Restaurants fetched and stored: " + restaurantsData);
            } else {
                System.err.println("Failed to fetch restaurants. Status code: " + response.statusCode());
                restaurantsData = List.of(); // Set to empty list to avoid null pointer exceptions
            }
        } catch (Exception e) {
            System.err.println("Error during fetching restaurants: " + e.getMessage());
            restaurantsData = List.of(); // Set to empty list to avoid null pointer exceptions
        }
    }

    @PostMapping("/validateOrder")
    public ResponseEntity<Map<String, String>> validateOrder(@RequestBody Map<String, Object> order) {
        // Default validation code and order status
        String validationCode = "NO_ERROR";
        String orderStatus = "VALID";

        try {
            // Validate root-level fields
            if (order == null ||
                    !order.containsKey("orderNo") ||
                    !order.containsKey("orderDate") ||
                    !order.containsKey("creditCardInformation") ||
                    !order.containsKey("pizzasInOrder") ||
                    !order.containsKey("priceTotalInPence")) {
                return generateResponse("MISSING_REQUIRED_FIELDS", "INVALID");
            }

            // Extract nested fields
            Map<String, Object> creditCardInfo = (Map<String, Object>) order.get("creditCardInformation");
            if (creditCardInfo == null ||
                    !creditCardInfo.containsKey("creditCardNumber") ||
                    !creditCardInfo.containsKey("creditCardExpiry") ||
                    !creditCardInfo.containsKey("cvv")) {
                return generateResponse("MISSING_CREDIT_CARD_FIELDS", "INVALID");
            }

            String creditCardNumber = (String) creditCardInfo.get("creditCardNumber");
            String creditCardExpiry = (String) creditCardInfo.get("creditCardExpiry");
            String cvv = (String) creditCardInfo.get("cvv");
            String orderDate = (String) order.get("orderDate");

            // Validate credit card fields
            if (creditCardNumber == null || creditCardNumber.isEmpty()) {
                return generateResponse("CARD_NUMBER_INVALID", "INVALID");
            } else if (!isValidCreditCardNumber(creditCardNumber)) {
                return generateResponse("CARD_NUMBER_INVALID", "INVALID");
            }

            if (creditCardExpiry == null || creditCardExpiry.isEmpty()) {
                return generateResponse("EXPIRY_DATE_INVALID", "INVALID");
            } else if (!isValidExpiryDate(creditCardExpiry)) {
                return generateResponse("EXPIRY_DATE_INVALID", "INVALID");
            } else if (isExpiryDateBeforeOrderDate(creditCardExpiry, orderDate)) {
                return generateResponse("EXPIRY_DATE_INVALID", "INVALID");
            }

            if (cvv == null || cvv.isEmpty()) {
                return generateResponse("CVV_INVALID", "INVALID");
            } else if (!isValidCvv(cvv)) {
                return generateResponse("CVV_INVALID", "INVALID");
            }

            // Validate pizza array
            if (!(order.get("pizzasInOrder") instanceof List)) {
                return generateResponse("PIZZA_NOT_DEFINED", "INVALID");
            } else {
                List<Map<String, Object>> pizzasInOrder = (List<Map<String, Object>>) order.get("pizzasInOrder");
                if (pizzasInOrder.isEmpty()) {
                    return generateResponse("EMPTY_ORDER", "INVALID");
                }

                // Validate individual pizzas
                boolean allPizzasExist = pizzasInOrder.stream().allMatch(pizza -> {
                    if (!pizza.containsKey("name") || !pizza.containsKey("priceInPence")) {
                        return false;
                    }

                    String pizzaName = ((String) pizza.get("name")).trim(); // Normalize pizza name
                    boolean pizzaExists = restaurantsData.stream().anyMatch(restaurant -> {
                        List<Map<String, Object>> menu = (List<Map<String, Object>>) restaurant.get("menu");
                        return menu.stream().anyMatch(menuItem -> menuItem.get("name").equals(pizzaName));
                    });

                    if (!pizzaExists) {
                        System.err.println("Pizza not defined: " + pizzaName);
                        return false;
                    }
                    return true;
                });

                if (!allPizzasExist) {
                    return generateResponse("PIZZA_NOT_DEFINED", "INVALID");
                }

                // Validate pizza prices
                boolean allPricesValid = pizzasInOrder.stream().allMatch(pizza -> {
                    String pizzaName = ((String) pizza.get("name")).trim();
                    int pizzaPrice = (int) pizza.get("priceInPence");

                    boolean priceMatches = restaurantsData.stream().anyMatch(restaurant -> {
                        List<Map<String, Object>> menu = (List<Map<String, Object>>) restaurant.get("menu");
                        return menu.stream().anyMatch(menuItem -> menuItem.get("name").equals(pizzaName) &&
                                (int) menuItem.get("priceInPence") == pizzaPrice);
                    });

                    if (!priceMatches) {
                        System.err.println("Price for pizza does not match: " + pizzaName);
                        return false;
                    }
                    return true;
                });

                if (!allPricesValid) {
                    return generateResponse("PRICE_FOR_PIZZA_INVALID", "INVALID");
                }

                // Check maximum pizza count
                if (pizzasInOrder.size() > 4) {
                    return generateResponse("MAX_PIZZA_COUNT_EXCEEDED", "INVALID");
                }

                // Validate pizzas from the same restaurant
                List<String> pizzaRestaurantNames = pizzasInOrder.stream().map(pizza -> {
                    String pizzaName = ((String) pizza.get("name")).trim(); // Normalize pizza name
                    return restaurantsData.stream()
                            .filter(restaurant -> {
                                List<Map<String, Object>> menu = (List<Map<String, Object>>) restaurant.get("menu");
                                return menu.stream().anyMatch(menuItem -> menuItem.get("name").equals(pizzaName));
                            })
                            .map(restaurant -> (String) restaurant.get("name"))
                            .findFirst()
                            .orElse(null);
                }).collect(Collectors.toList());

                boolean isFromSingleRestaurant = pizzaRestaurantNames.stream().distinct().count() == 1;
                if (!isFromSingleRestaurant) {
                    return generateResponse("PIZZA_FROM_MULTIPLE_RESTAURANTS", "INVALID");
                }

                // Validate restaurant open on order date
                String restaurantName = pizzaRestaurantNames.get(0);
                boolean isRestaurantOpen = restaurantsData.stream().anyMatch(restaurant -> {
                    if (restaurant.get("name").equals(restaurantName)) {
                        List<String> openingDays = (List<String>) restaurant.get("openingDays");
                        String orderDay = getDayOfWeek(orderDate);
                        return openingDays.contains(orderDay);
                    }
                    return false;
                });

                if (!isRestaurantOpen) {
                    return generateResponse("RESTAURANT_CLOSED", "INVALID");
                }

                // Validate total price
                int calculatedTotal = calculateTotalPrice(pizzasInOrder);
                int givenTotal = (int) order.get("priceTotalInPence");
                if (calculatedTotal != givenTotal) {
                    System.err.println("Total price mismatch. Calculated: " + calculatedTotal + " Given: " + givenTotal);
                    return generateResponse("TOTAL_INCORRECT", "INVALID");
                }
            }
        } catch (Exception e) {
            System.err.println("Error during validation: " + e.getMessage());
            return generateResponse("INTERNAL_VALIDATION_ERROR", "INVALID");
        }

        // If all validations pass
        return generateResponse(validationCode, orderStatus);
    }

    private boolean isValidCreditCardNumber(String creditCardNumber) {
        // Ensure credit card number is 16 digits long
        return creditCardNumber != null && creditCardNumber.matches("\\d{16}");
    }

    private boolean isValidExpiryDate(String expiryDate) {
        // Ensure expiry date is in MM/YY format
        return expiryDate != null && expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}");
    }

    private boolean isExpiryDateBeforeOrderDate(String expiryDate, String orderDate) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/yy");
            Date expiry = dateFormat.parse(expiryDate);

            SimpleDateFormat orderDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date order = orderDateFormat.parse(orderDate);

            return expiry.before(order);
        } catch (Exception e) {
            return true; // If parsing fails, consider it invalid
        }
    }

    private boolean isValidCvv(String cvv) {
        // Ensure CVV is 3 digits
        return cvv != null && cvv.matches("\\d{3}");
    }

    private int calculateTotalPrice(List<Map<String, Object>> pizzasInOrder) {
        int total = 100; // Base cost
        for (Map<String, Object> pizza : pizzasInOrder) {
            total += (int) pizza.get("priceInPence");
        }
        return total;
    }

    private String getDayOfWeek(String date) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date parsedDate = dateFormat.parse(date);
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.ENGLISH); // 指定为英文格式
            return dayFormat.format(parsedDate).toUpperCase(); // 转为大写格式，如 "MONDAY"
        } catch (Exception e) {
            System.err.println("Error parsing date: " + e.getMessage());
            return "";
        }
    }

    private ResponseEntity<Map<String, String>> generateResponse(String validationCode, String orderStatus) {
        return ResponseEntity.ok(Map.of(
                "orderValidationCode", validationCode,
                "orderStatus", orderStatus
        ));
    }
}
