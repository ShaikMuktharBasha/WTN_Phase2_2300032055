package edu.wtn.attendance;


import edu.wtn.common.Contracts.StudentReference;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="student-service")
public interface StudentClient {
    @GetMapping("/internal/students/{id}") StudentReference get(@PathVariable long id);
    @GetMapping("/internal/students/by-email") StudentReference byEmail(@RequestParam String email);
}
