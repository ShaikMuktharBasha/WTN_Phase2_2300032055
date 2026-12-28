package edu.wtn.auth;


import edu.wtn.common.Contracts.Registration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="student-service")
public interface StudentClient {
    @PostMapping("/internal/students/registration")
    void register(@RequestBody Registration profile);
}
