package org.example.ilp_submission_1.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GetController {
    @GetMapping("/uuid")
    public String studentId() {
        return "s2321895";
    }
}
 