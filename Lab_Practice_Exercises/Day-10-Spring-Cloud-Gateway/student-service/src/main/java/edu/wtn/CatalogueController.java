package edu.wtn;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CatalogueController {
    private final CourseClient client;

    public CatalogueController(CourseClient client) {
        this.client = client;
    }

    @GetMapping("/students/catalogue")
    public List<CourseClient.CourseSummary> catalogue() {
        return client.all();
    }
}
