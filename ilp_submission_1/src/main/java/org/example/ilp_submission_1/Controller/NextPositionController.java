package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
public class NextPositionController {


    @PostMapping("/nextPosition")
    public ResponseEntity<LngLat> getNextPosition(@RequestBody NextPositionRequest request) {
        try {

            LngLat start = request.getStart();
            Double angle = request.getAngle();

            // Check if positions or their fields are null (empty body or missing fields)
            if (start == null || angle == null ||
                    start.getLat() == null || start.getLng() == null) {
                return ResponseEntity.badRequest().build();
            }

            double startLng = request.getStart().getLng();
            double startLat = request.getStart().getLat();


            // Calculate the drone's next position
            LngLat nextPosition = calculateNextPosition(startLng, startLat, angle);

            // Return 200 status code and calculation result
            return ResponseEntity.ok(nextPosition);
        } catch (Exception e) {
            // If an exception occurs, return a 400 status code (Bad Request)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // calculate net position
    private LngLat calculateNextPosition(double startLng, double startLat, Double angle) {
        // 将角度转换为弧度
        double angleRad = Math.toRadians(angle);

        // Calculate new latitude
        double newLatRad = startLat + (0.00015 * Math.cos(angleRad));
        //

        if (newLatRad >= 90) {
            newLatRad = 180 - newLatRad;
        }
        else if (newLatRad <= -90) {
            newLatRad = -180 - newLatRad;
        }
        // Calculate the new longitude
        double newLngRad = startLng + (0.00015 * Math.sin(angleRad));
        if (newLngRad >=180){
            newLngRad = newLngRad - 360;
        }


        // return new position
        return new LngLat(newLngRad, newLatRad);
    }
}
