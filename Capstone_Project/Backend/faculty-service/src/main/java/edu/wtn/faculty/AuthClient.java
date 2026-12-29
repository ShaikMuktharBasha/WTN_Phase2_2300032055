package edu.wtn.faculty;


import edu.wtn.common.Contracts.AccountProvision;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="auth-service")
public interface AuthClient {
    @PostMapping("/internal/accounts/faculty")
    void provision(@RequestBody AccountProvision account);
}
