package edu.wtn.auth;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name="Authentication",description="Student registration, account credentials and browser sessions")
@RestController
public class AuthController {
    private final AuthService service;
    private final boolean secureCookie;

    public AuthController(AuthService service,@Value("${portal.cookie.secure:false}") boolean secureCookie) {
        this.service=service;this.secureCookie=secureCookie;
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Register a student account",security={})
    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Signup input) { service.register(input.profile(),input.password()); }

    @io.swagger.v3.oas.annotations.Operation(summary="Authenticate an account",security={})
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody Credentials input,
        @RequestHeader(name="X-Portal-Client",defaultValue="browser") String client) {
        var login=service.login(input.email(),input.password());
        if ("cli".equals(client)) return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(login);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header(HttpHeaders.SET_COOKIE,
            cookie(login.token(),Duration.ofSeconds(login.expiresIn())))
            .body(new Identity(login.email(),login.role()));
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Read the current account identity")
    @GetMapping("/auth/me")
    public Identity me(Authentication auth) {
        var authority=auth.getAuthorities().stream().findFirst().orElseThrow();
        return new Identity(auth.getName(),authority.getAuthority().substring(5));
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Clear the browser session",security={})
    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,cookie("",Duration.ZERO)).build();
    }

    @PostMapping("/internal/accounts/faculty") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void provision(@Valid @RequestBody AccountProvision input) { service.provisionFaculty(input); }

    private String cookie(String token,Duration age) {
        return ResponseCookie.from(BusinessConfiguration.SESSION_COOKIE,token)
            .httpOnly(true).secure(secureCookie).sameSite("Strict").path("/api").maxAge(age).build().toString();
    }

    public record Signup(@NotNull @Valid Registration profile,@NotBlank @Size(min=10,max=72) String password) {}
    public record Credentials(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=72) String password) {}
    public record Identity(String email,String role) {}
}
