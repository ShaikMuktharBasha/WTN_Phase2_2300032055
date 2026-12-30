package edu.wtn.auth;

import edu.wtn.common.Contracts.FacultyRegistration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="faculty-service")
public interface FacultyRegistrationClient {
    @PostMapping("/internal/faculty/registration")
    void register(@RequestBody FacultyRegistration profile);
}
