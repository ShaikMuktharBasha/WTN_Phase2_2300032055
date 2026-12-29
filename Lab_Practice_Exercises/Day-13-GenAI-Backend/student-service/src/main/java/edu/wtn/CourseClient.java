package edu.wtn;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "course-service")
public interface CourseClient {
    @GetMapping("/courses")
    List<CourseSummary> all();

    record CourseSummary(Long id, String code, String title, int credits) {}
}
