package edu.wtn.course;


import edu.wtn.common.Contracts.FacultyReference;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="faculty-service")
public interface FacultyClient {
    @GetMapping("/internal/faculty/{id}") FacultyReference get(@PathVariable long id);
    @GetMapping("/internal/faculty/by-email") FacultyReference byEmail(@RequestParam String email);
}
