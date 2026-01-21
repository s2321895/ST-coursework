package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
public class IsCloseToController {

    private static final double CLOSE_THRESHOLD = 0.00015;

    @PostMapping("/isCloseTo")
    public ResponseEntity<Boolean> isCloseTo(@RequestBody LngLatPairRequest request) {
        try {
            LngLatPairRequest.Position pos1 = request.getPosition1();
            LngLatPairRequest.Position pos2 = request.getPosition2();

            // Check if positions or their fields are null (empty body or missing fields)
            if (pos1 == null || pos2 == null ||
                    pos1.getLat() == null || pos1.getLng() == null ||
                    pos2.getLat() == null || pos2.getLng() == null) {
                return ResponseEntity.badRequest().build();
            }

            // Extract the latitude and longitude of location 1 and location 2
            double lng1 = request.getPosition1().getLng();
            double lat1 = request.getPosition1().getLat();
            double lng2 = request.getPosition2().getLng();
            double lat2 = request.getPosition2().getLat();

            if ((lng1 < -180) || (lat1 < -90) || (lat2 < -90) || (lng2 < -180) || (lng1 > 180) || (lng2 > 180) || (lat1 > 90) || (lat2 > 90) ) {
                return ResponseEntity.badRequest().build();
            }

            // Calculate the Euclidean distance between two points
            double distance = calculateEuclideanDistance(lng1, lat1, lng2, lat2);

            // Calculate the Euclidean distance between two points
            boolean isClose = distance < CLOSE_THRESHOLD;

            // Return 200 status code and calculation result
            return ResponseEntity.ok(isClose);
        } catch (Exception e) {
            // If an exception occurs, return a 400 status code (Bad Request)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // Auxiliary methods, calculating Euclidean distances
    private double calculateEuclideanDistance(double lng1, double lat1, double lng2, double lat2) {
        return Math.sqrt(Math.pow(lng2 - lng1, 2) + Math.pow(lat2 - lat1, 2));
    }
}
