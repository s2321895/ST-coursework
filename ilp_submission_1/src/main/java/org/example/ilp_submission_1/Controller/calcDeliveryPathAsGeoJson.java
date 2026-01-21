package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class calcDeliveryPathAsGeoJson {

    private calcDeliveryPath deliveryPathService;

    // Constructor to initialize the calcDeliveryPath instance
    public calcDeliveryPathAsGeoJson() {
        deliveryPathService = new calcDeliveryPath();
        deliveryPathService.init(); // Initialize the calcDeliveryPath instance with mock data
    }

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public ResponseEntity<Object> calcDeliveryPathAsGeoJson(@RequestBody Map<String, Object> order) {
        try {
            System.out.println("Received order for GeoJSON path: " + order); // Debug log

            // Validate order by reusing the validation logic from calcDeliveryPath
            ResponseEntity<Map<String, String>> validationResponse = deliveryPathService.callValidateOrder(order);
            if (!"VALID".equals(validationResponse.getBody().get("orderStatus"))) {
                return ResponseEntity.badRequest().body(validationResponse.getBody());
            }

            // Extract restaurant location from the first pizza in the order
            List<Map<String, Object>> pizzasInOrder = (List<Map<String, Object>>) order.get("pizzasInOrder");
            if (pizzasInOrder == null || pizzasInOrder.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No pizzas in order"));
            }

            String pizzaName = ((String) pizzasInOrder.get(0).get("name")).trim();
            Map<String, Double> restaurantLocation = deliveryPathService.getRestaurantLocation(pizzaName);
            if (restaurantLocation == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid restaurant location for pizza: " + pizzaName));
            }

            // Calculate the delivery path (reuse logic from calcDeliveryPath)
            List<Map<String, Double>> deliveryPath = deliveryPathService.calculatePath(restaurantLocation);
            if (deliveryPath.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No valid delivery path found"));
            }

            // Convert delivery path to GeoJSON format
            Map<String, Object> geoJson = createGeoJson(deliveryPath);
            System.out.println("Generated GeoJSON: " + geoJson); // Debug log

            // Return the GeoJSON object
            return ResponseEntity.ok(geoJson);
        } catch (Exception e) {
            System.err.println("Error generating GeoJSON: " + e.getMessage());
            e.printStackTrace(); // Log the stack trace
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }


    private Map<String, Object> createGeoJson(List<Map<String, Double>> path) {
        // GeoJSON structure with LineString geometry
        Map<String, Object> geoJson = new HashMap<>();
        geoJson.put("type", "FeatureCollection");

        Map<String, Object> feature = new HashMap<>();
        feature.put("type", "Feature");

        Map<String, Object> geometry = new HashMap<>();
        geometry.put("type", "LineString");

        // Collect coordinates in [lng, lat] format
        List<List<Double>> coordinates = path.stream()
                .map(point -> Arrays.asList(point.get("lng"), point.get("lat")))
                .collect(Collectors.toList());
        geometry.put("coordinates", coordinates);

        feature.put("geometry", geometry);
        feature.put("properties", new HashMap<>()); // No additional properties for now

        geoJson.put("features", Collections.singletonList(feature));
        return geoJson;
    }
}

