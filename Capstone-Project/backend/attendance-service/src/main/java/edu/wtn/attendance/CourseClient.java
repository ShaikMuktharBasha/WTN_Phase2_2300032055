package edu.wtn.attendance;


import edu.wtn.common.Contracts.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="course-service")
public interface CourseClient {
    @GetMapping("/internal/courses/{id}") CourseReference get(@PathVariable long id);
    @GetMapping("/internal/enrollments/{course}/{student}")
    EnrollmentReference enrollment(@PathVariable long course,@PathVariable long student);
}
