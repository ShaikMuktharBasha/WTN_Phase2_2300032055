package edu.wtn.auth;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Duration;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name="Authentication",description="Student registration, account credentials and browser sessions")
@RestController
public class AuthController {
    private final AuthService service;
    private static final String GOOGLE_NONCE_COOKIE="portal_google_nonce";
    private static final Duration GOOGLE_CHALLENGE_LIFETIME=Duration.ofMinutes(10);
    private final SecureRandom random=new SecureRandom();
    private final boolean secureCookie;
    private final GoogleIdentity google;
    private final StaffInvitations staff;

    public AuthController(AuthService service,GoogleIdentity google,StaffInvitations staff,@Value("${portal.cookie.secure:false}") boolean secureCookie) {
        this.service=service;this.google=google;this.staff=staff;this.secureCookie=secureCookie;
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Register a student account",security={})
    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Signup input) { service.register(input.profile(),input.password()); }

    @PostMapping("/auth/staff-invitations") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffInvitations.Issued> inviteStaff(@Valid @RequestBody StaffInvitations.Request input) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(staff.issue(input));
    }

    @PostMapping("/auth/register/staff") @ResponseStatus(HttpStatus.CREATED)
    public void registerStaff(@Valid @RequestBody StaffInvitations.Signup input) { staff.redeem(input); }

    @io.swagger.v3.oas.annotations.Operation(summary="Authenticate an account",security={})
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody Credentials input,
        @RequestHeader(name="X-Portal-Client",defaultValue="browser") String client) {
        var login=service.login(input.email(),input.password());
        if ("cli".equals(client)) return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(login);
        return browserSession(login).body(identity(login.email(),login.role()));
    }

    @PostMapping("/auth/google/challenge")
    public ResponseEntity<GoogleChallenge> googleChallenge() {
        if (!google.enabled()) return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
        byte[] buffer=new byte[32];
        random.nextBytes(buffer);
        String nonce=Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .header(HttpHeaders.SET_COOKIE,googleNonceCookie(nonce,GOOGLE_CHALLENGE_LIFETIME))
            .body(new GoogleChallenge(google.clientId(),nonce));
    }

    @PostMapping("/auth/google")
    public ResponseEntity<?> googleLogin(@Valid @RequestBody GoogleCredential input,
        @CookieValue(name=GOOGLE_NONCE_COOKIE,required=false) String nonce) {
        var login=service.loginWithGoogle(google.verify(input.credential(),nonce),input.password());
        if (login==null) return ResponseEntity.accepted().cacheControl(CacheControl.noStore()).build();
        return browserSession(login).header(HttpHeaders.SET_COOKIE,googleNonceCookie("",Duration.ZERO))
            .body(identity(login.email(),login.role()));
    }

    @PostMapping("/auth/google/profile")
    public ResponseEntity<Identity> googleProfile(Authentication auth,@Valid @RequestBody Registration profile) {
        var login=service.completeGoogleProfile(auth.getName(),profile);
        return browserSession(login).body(identity(login.email(),login.role()));
    }

    private static Identity identity(String email,String role) {
        boolean profileRequired="ONBOARDING".equals(role);
        return new Identity(email,profileRequired?"STUDENT":role,profileRequired);
    }

    private ResponseEntity.BodyBuilder browserSession(AuthService.Session login) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header(HttpHeaders.SET_COOKIE,
            cookie(login.token(),Duration.ofSeconds(login.expiresIn())));
    }

    private String googleNonceCookie(String nonce,Duration age) {
        return ResponseCookie.from(GOOGLE_NONCE_COOKIE,nonce).httpOnly(true).secure(secureCookie)
            .sameSite("Strict").path("/api/auth/google").maxAge(age).build().toString();
    }

    @io.swagger.v3.oas.annotations.Operation(summary="Read the current account identity")
    @GetMapping("/auth/me")
    public Identity me(Authentication auth) {
        var authority=auth.getAuthorities().stream().findFirst().orElseThrow();
        return identity(auth.getName(),authority.getAuthority().substring(5));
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
    public record Identity(String email,String role,boolean profileRequired) {}
    public record GoogleChallenge(String clientId,String nonce) {}
    public record GoogleCredential(@NotBlank @Size(max=8192) String credential,@Size(max=72) String password) {}
}
