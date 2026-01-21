package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
public class IsInRegionController {

    private static final double CLOSE_THRESHOLD = 0.00015;

    @PostMapping("/isInRegion")
    public ResponseEntity<Boolean> isInRegion(@RequestBody IsInRegionRequest request) {
        try {
            // Location of extraction point
            LngLat position = request.getPosition();
            // Extract the vertices of the polygon
            List<LngLat> vertices = request.getRegion().getVertices();

            IsInRegionRequest.Region region = request.getRegion();

            if (position == null || vertices == null ||
                    region == null ) {
                return ResponseEntity.badRequest().build();
            }

            // Check if the polygon is closed, if not return 400
            if (!isPolygonClosed(vertices)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
            }

            // Check the distance between vertices
            for (int i = 0; i < vertices.size() - 1; i++) {
                LngLat pos1 = vertices.get(i);
                LngLat pos2 = vertices.get(i + 1);


                // Call the isCloseTo method to determine the distance.
                if (isCloseTo(pos1, pos2)) {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Use the ray method to check if a point is inside a polygon
            boolean isInside = isPointInPolygon(position, vertices);

            // Return 200 status code and calculation result
            return ResponseEntity.ok(isInside);
        } catch (Exception e) {
            // If an exception occurs, return a 400 status code (Bad Request)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
        }
    }

    // Check if the polygon is closed
    private boolean isPolygonClosed(List<LngLat> vertices) {
        if (vertices == null || vertices.isEmpty()) {
            return false;
        }
        LngLat first = vertices.get(0);
        LngLat last = vertices.get(vertices.size() - 1);
        return first.getLng() == last.getLng() && first.getLat() == last.getLat();
    }

    // Check if vertices are too close
    private boolean isCloseTo(LngLat pos1, LngLat pos2) {
        if (pos1 == null || pos2 == null) {
            return false;
        }
        double distance = calculateEuclideanDistance(pos1.getLng(), pos1.getLat(), pos2.getLng(), pos2.getLat());
        return distance < CLOSE_THRESHOLD;
    }

    // Check if a point is inside a polygon using ray-casting
    private boolean isPointInPolygon(LngLat point, List<LngLat> vertices) {
        int intersectCount = 0;
        for (int i = 0; i < vertices.size() - 1; i++) {
            LngLat v1 = vertices.get(i);
            LngLat v2 = vertices.get(i + 1);

            if (((v1.getLat() > point.getLat()) != (v2.getLat() > point.getLat())) &&
                    (point.getLng() < (v2.getLng() - v1.getLng()) * (point.getLat() - v1.getLat()) / (v2.getLat() - v1.getLat()) + v1.getLng())) {
                intersectCount++;
            }
        }
        return intersectCount % 2 == 1;
    }


    // Auxiliary methods, calculating Euclidean distances
    private double calculateEuclideanDistance(double lng1, double lat1, double lng2, double lat2) {
        return Math.sqrt(Math.pow(lng2 - lng1, 2) + Math.pow(lat2 - lat1, 2));
    }
}

