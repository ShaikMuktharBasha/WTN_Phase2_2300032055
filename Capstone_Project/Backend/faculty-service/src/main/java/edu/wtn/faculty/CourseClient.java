package edu.wtn.faculty;


import edu.wtn.common.Contracts.*;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="course-service")
public interface CourseClient {
    @GetMapping("/internal/departments/{id}") DepartmentReference department(@PathVariable long id);
    @GetMapping("/internal/courses/by-faculty/{id}") List<CourseReference> courses(@PathVariable long id);
}
