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

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class calcDeliveryPath {


    private List<Map<String, Object>> centralArea;
    private List<Map<String, Object>> noFlyZones;
    private List<Map<String, Object>> restaurantData;

    // Initialization function
    public calcDeliveryPath() {
        init();
    }

    public void init() {
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        // Fetch centralArea
        String centralAreaUrl = "https://ilp-rest-2024.azurewebsites.net/centralArea";
        HttpRequest centralAreaRequest = HttpRequest.newBuilder()
                .uri(URI.create(centralAreaUrl))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(centralAreaRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                centralArea = List.of(mapper.readValue(response.body(), Map.class));
                System.out.println("Central Area fetched and stored: " + centralArea);
            } else {
                System.err.println("Failed to fetch centralArea. Status code: " + response.statusCode());
                centralArea = List.of();
            }
        } catch (Exception e) {
            System.err.println("Error during fetching centralArea: " + e.getMessage());
            centralArea = List.of();
        }

        // Fetch noFlyZones
        String noFlyZonesUrl = "https://ilp-rest-2024.azurewebsites.net/noFlyZones";
        HttpRequest noFlyZonesRequest = HttpRequest.newBuilder()
                .uri(URI.create(noFlyZonesUrl))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(noFlyZonesRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                noFlyZones = mapper.readValue(response.body(), List.class);
                System.out.println("No-Fly Zones fetched and stored: " + noFlyZones);
            } else {
                System.err.println("Failed to fetch noFlyZones. Status code: " + response.statusCode());
                noFlyZones = List.of();
            }
        } catch (Exception e) {
            System.err.println("Error during fetching noFlyZones: " + e.getMessage());
            noFlyZones = List.of();
        }

        // Fetch restaurant data
        String restaurantUrl = "https://ilp-rest-2024.azurewebsites.net/restaurants";
        HttpRequest restaurantRequest = HttpRequest.newBuilder()
                .uri(URI.create(restaurantUrl))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(restaurantRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                restaurantData = mapper.readValue(response.body(), List.class);
                System.out.println("Restaurant data fetched and stored: " + restaurantData);
            } else {
                System.err.println("Failed to fetch restaurant data. Status code: " + response.statusCode());
                restaurantData = List.of();
            }
        } catch (Exception e) {
            System.err.println("Error during fetching restaurant data: " + e.getMessage());
            restaurantData = List.of();
        }
    }

    @PostMapping("/calcDeliveryPath")
    public ResponseEntity<Object> calcDeliveryPath(@RequestBody Map<String, Object> order) {
        try {
            System.out.println("Received order: " + order); // Debug log

            // Validate order by calling ValidateOrder
            ResponseEntity<Map<String, String>> validationResponse = callValidateOrder(order);
            System.out.println("Validation response: " + validationResponse.getBody()); // Debug log
            if (!"VALID".equals(validationResponse.getBody().get("orderStatus"))) {
                return ResponseEntity.badRequest().body(validationResponse.getBody());
            }

            // Extract restaurant location from the first pizza
            List<Map<String, Object>> pizzasInOrder = (List<Map<String, Object>>) order.get("pizzasInOrder");
            if (pizzasInOrder == null || pizzasInOrder.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No pizzas in order"));
            }

            String pizzaName = ((String) pizzasInOrder.get(0).get("name")).trim();
            System.out.println("First pizza name: " + pizzaName); // Debug log

            Map<String, Double> restaurantLocation = getRestaurantLocation(pizzaName);
            if (restaurantLocation == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid restaurant location for pizza: " + pizzaName));
            }
            System.out.println("Restaurant location: " + restaurantLocation); // Debug log

            // Calculate delivery path using A* algorithm
            List<Map<String, Double>> deliveryPath = calculatePath(restaurantLocation);
            System.out.println("Calculated delivery path: " + deliveryPath); // Debug log

            // Return the path
            return ResponseEntity.ok(deliveryPath);
        } catch (Exception e) {
            System.err.println("Error calculating delivery path: " + e.getMessage());
            e.printStackTrace(); // Log the stack trace
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    ResponseEntity<Map<String, String>> callValidateOrder(Map<String, Object> order) {
        ValidateOrder validateOrder = new ValidateOrder();
        return validateOrder.validateOrder(order);
    }

    Map<String, Double> getRestaurantLocation(String pizzaName) {
        return restaurantData.stream()
                .filter(restaurant -> {
                    List<Map<String, Object>> menu = (List<Map<String, Object>>) restaurant.get("menu");
                    return menu.stream().anyMatch(item ->
                            item.get("name").toString().equalsIgnoreCase(pizzaName.trim()) // Case-insensitive match
                    );
                })
                .map(restaurant -> (Map<String, Double>) restaurant.get("location"))
                .findFirst()
                .orElse(null);
    }


    List<Map<String, Double>> calculatePath(Map<String, Double> restaurantLocation) {
        double startLng = restaurantLocation.get("lng");
        double startLat = restaurantLocation.get("lat");
        double endLng = -3.186874; // Appleton Tower longitude
        double endLat = 55.944494; // Appleton Tower latitude

        PriorityQueue<Node> openList = new PriorityQueue<>();
        Set<Node> closedList = new HashSet<>();

        Node startNode = new Node(startLng, startLat, 0, heuristic(startLng, startLat, endLng, endLat));
        openList.add(startNode);

        Map<Node, Node> cameFrom = new HashMap<>();

        while (!openList.isEmpty()) {
            Node current = openList.poll();
            System.out.println("Current node: " + current); // Debug log

            if (isGoal(current, endLng, endLat)) {
                return reconstructPath(cameFrom, current);
            }

            closedList.add(current);

            for (Node neighbor : generateNeighbors(current)) {
                if (closedList.contains(neighbor) || isInNoFlyZone(neighbor)) {
                    continue;
                }

                double tentativeG = current.g + distance(current, neighbor);

                if (!openList.contains(neighbor) || tentativeG < neighbor.g) {
                    cameFrom.put(neighbor, current);
                    neighbor.g = tentativeG;
                    neighbor.f = neighbor.g + heuristic(neighbor.lng, neighbor.lat, endLng, endLat);

                    if (!openList.contains(neighbor)) {
                        openList.add(neighbor);
                    }
                }
            }
        }

        // Return an empty path if no valid path is found
        return Collections.emptyList();
    }

    private boolean isGoal(Node node, double endLng, double endLat) {
        return Math.abs(node.lng - endLng) < 0.0001 && Math.abs(node.lat - endLat) < 0.0001;
    }

    private double heuristic(double lng, double lat, double endLng, double endLat) {
        return Math.sqrt(Math.pow(endLng - lng, 2) + Math.pow(endLat - lat, 2));
    }

    private List<Node> generateNeighbors(Node node) {
        double step = 0.00015; // Step size
        List<Node> neighbors = new ArrayList<>();

        // Add neighbors in 16 directions based on compass angles
        neighbors.add(new Node(node.lng + step, node.lat, 0, 0));             // East (0 degrees)
        neighbors.add(new Node(node.lng - step, node.lat, 0, 0));             // West (180 degrees)
        neighbors.add(new Node(node.lng, node.lat + step, 0, 0));             // North (90 degrees)
        neighbors.add(new Node(node.lng, node.lat - step, 0, 0));             // South (270 degrees)

        neighbors.add(new Node(node.lng + step, node.lat + step, 0, 0));     // Northeast (45 degrees)
        neighbors.add(new Node(node.lng - step, node.lat + step, 0, 0));     // Northwest (135 degrees)
        neighbors.add(new Node(node.lng + step, node.lat - step, 0, 0));     // Southeast (315 degrees)
        neighbors.add(new Node(node.lng - step, node.lat - step, 0, 0));     // Southwest (225 degrees)

        neighbors.add(new Node(node.lng + 0.5 * step, node.lat + step, 0, 0)); // NNE (22.5 degrees)
        neighbors.add(new Node(node.lng - 0.5 * step, node.lat + step, 0, 0)); // NNW (157.5 degrees)
        neighbors.add(new Node(node.lng + 0.5 * step, node.lat - step, 0, 0)); // SSE (337.5 degrees)
        neighbors.add(new Node(node.lng - 0.5 * step, node.lat - step, 0, 0)); // SSW (202.5 degrees)

        neighbors.add(new Node(node.lng + step, node.lat + 0.5 * step, 0, 0)); // ENE (67.5 degrees)
        neighbors.add(new Node(node.lng - step, node.lat + 0.5 * step, 0, 0)); // WNW (112.5 degrees)
        neighbors.add(new Node(node.lng + step, node.lat - 0.5 * step, 0, 0)); // ESE (292.5 degrees)
        neighbors.add(new Node(node.lng - step, node.lat - 0.5 * step, 0, 0)); // WSW (247.5 degrees)

        return neighbors;
    }

    private boolean isValidDirection(Node start, Node end) {
        double dx = end.lng - start.lng;
        double dy = end.lat - start.lat;
        double angle = Math.toDegrees(Math.atan2(dy, dx));

        if (angle < 0) {
            angle += 360;
        }

        // Check if angle matches one of the 16 compass directions
        double[] validAngles = {0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5, 180, 202.5, 225, 247.5, 270, 292.5, 315, 337.5};
        for (double validAngle : validAngles) {
            if (Math.abs(angle - validAngle) < 1e-6) {
                return true;
            }
        }

        return false;
    }


    private boolean isInNoFlyZone(Node node) {
        for (Map<String, Object> zone : noFlyZones) {
            List<Map<String, Double>> vertices = (List<Map<String, Double>>) zone.get("vertices");
            if (isPointInPolygon(node.lng, node.lat, vertices)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPointInPolygon(double lng, double lat, List<Map<String, Double>> polygon) {
        int intersections = 0;
        for (int i = 0; i < polygon.size(); i++) {
            Map<String, Double> p1 = polygon.get(i);
            Map<String, Double> p2 = polygon.get((i + 1) % polygon.size());
            if (rayIntersectsSegment(lng, lat, p1, p2)) {
                intersections++;
            }
        }
        return intersections % 2 == 1;
    }

    private boolean rayIntersectsSegment(double lng, double lat, Map<String, Double> p1, Map<String, Double> p2) {
        double p1Lat = p1.get("lat");
        double p1Lng = p1.get("lng");
        double p2Lat = p2.get("lat");
        double p2Lng = p2.get("lng");

        if (p1Lat > p2Lat) {
            double tempLat = p1Lat;
            double tempLng = p1Lng;
            p1Lat = p2Lat;
            p1Lng = p2Lng;
            p2Lat = tempLat;
            p2Lng = tempLng;
        }

        if (lat == p1Lat || lat == p2Lat) {
            lat += 0.0001;
        }

        if (lat < p1Lat || lat > p2Lat || lng >= Math.max(p1Lng, p2Lng)) {
            return false;
        }

        if (lng < Math.min(p1Lng, p2Lng)) {
            return true;
        }

        double slope = (p2Lng - p1Lng) / (p2Lat - p1Lat);
        double intersectionLng = p1Lng + (lat - p1Lat) * slope;

        return lng < intersectionLng;
    }

    private double distance(Node n1, Node n2) {
        return Math.sqrt(Math.pow(n2.lng - n1.lng, 2) + Math.pow(n2.lat - n1.lat, 2));
    }

    private List<Map<String, Double>> reconstructPath(Map<Node, Node> cameFrom, Node current) {
        List<Map<String, Double>> path = new ArrayList<>();
        while (current != null) {
            path.add(0, Map.of("lng", current.lng, "lat", current.lat));
            current = cameFrom.get(current);
        }
        return path;
    }

    public ResponseEntity<Map<String, String>> validateOrder(Map<String, Object> validOrder) {
        return null;
    }

    public List<Map<String, Object>> getRestaurantData() {
        return restaurantData;
    }

    class Node implements Comparable<Node> {
        double lng, lat, g, f;

        Node(double lng, double lat, double g, double f) {
            this.lng = lng;
            this.lat = lat;
            this.g = g;
            this.f = f;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.f, other.f);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Node node = (Node) obj;
            return Double.compare(node.lng, lng) == 0 && Double.compare(node.lat, lat) == 0;
        }

        @Override
        public int hashCode() {
            return Objects.hash(lng, lat);
        }
    }
}


