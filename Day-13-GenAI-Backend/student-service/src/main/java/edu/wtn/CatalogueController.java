package edu.wtn;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CatalogueController {
    private final CourseClient client;
    private final io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry breakers;

    public CatalogueController(CourseClient client, io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry breakers) {
        this.client = client;
        this.breakers = breakers;
    }

    @GetMapping("/students/catalogue")
    public List<CourseClient.CourseSummary> catalogue() {
        try {
            return breakers.circuitBreaker("courses").executeSupplier(client::all);
        } catch (feign.FeignException | io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Course catalogue temporarily unavailable", e);
        }
    }
}
