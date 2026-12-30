package edu.wtn.auth;

import edu.wtn.common.Access;
import edu.wtn.common.Contracts.FacultyRegistration;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
class StaffInvitations {
    private static final Duration VALID_FOR=Duration.ofHours(24);
    private final SecureRandom random=new SecureRandom();
    private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder(12);
    private final StaffInvitationRepository invitations;
    private final AccountRepository accounts;
    private final AccountInsert inserts;
    private final FacultyRegistrationClient faculty;

    StaffInvitations(StaffInvitationRepository invitations,AccountRepository accounts,AccountInsert inserts,
                     FacultyRegistrationClient faculty) {
        this.invitations=invitations;
        this.accounts=accounts;
        this.inserts=inserts;
        this.faculty=faculty;
    }

    @Transactional
    public Issued issue(Request request) {
        String email=Access.email(request.email());
        var invite=invitations.lockByEmail(email).orElseGet(StaffInvitation::new);
        if (accounts.existsById(email)) throw new ResponseStatusException(CONFLICT,"An account already uses this email");
        byte[] bytes=new byte[24];
        random.nextBytes(bytes);
        String code=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        invite.email=email;
        invite.role=request.role();
        invite.codeHash=digest(code);
        invite.expiresAt=Instant.now().plus(VALID_FOR);
        invitations.save(invite);
        return new Issued(email,invite.role,code,invite.expiresAt);
    }

    @Transactional
    public void redeem(Signup signup) {
        String email=Access.email(signup.email());
        var invite=invitations.lockByEmail(email).orElseThrow(StaffInvitations::invalidInvite);
        if (invite.role!=signup.role() || !invite.expiresAt.isAfter(Instant.now())
            || !MessageDigest.isEqual(invite.codeHash,digest(signup.code()))) throw invalidInvite();
        if (accounts.existsById(email)) throw new ResponseStatusException(CONFLICT,"An account already uses this email");
        if ((signup.role()==Role.FACULTY)!=(signup.facultyProfile()!=null)) {
            throw new ResponseStatusException(BAD_REQUEST,"Faculty registration requires faculty profile details");
        }
        AuthService.validatePassword(signup.password());
        var account=new Account();
        account.email=email;
        account.role=Account.Role.valueOf(invite.role.name());
        account.passwordHash=passwords.encode(signup.password());
        account.active=true;
        inserts.insert(account);
        if (signup.facultyProfile()!=null) {
            var profile=signup.facultyProfile();
            faculty.register(new FacultyRegistration(profile.name(),profile.designation(),profile.departmentId(),email));
        }
        invitations.delete(invite);
    }

    private static byte[] digest(String code) {
        try { return MessageDigest.getInstance("SHA-256").digest(code.getBytes(StandardCharsets.UTF_8)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static ResponseStatusException invalidInvite() {
        return new ResponseStatusException(FORBIDDEN,"Use a valid invitation for the selected role and email");
    }

    enum Role { ADMIN,FACULTY }
    record Request(@NotBlank @Email @Size(max=254) String email,@NotNull Role role) {}
    record Issued(String email,Role role,String code,Instant expiresAt) {}
    record Signup(@NotBlank @Email @Size(max=254) String email,@NotNull Role role,
                  @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{32}") String code,
                  @NotBlank @Size(min=10,max=72) String password,@Valid FacultyProfile facultyProfile) {}
    record FacultyProfile(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String designation,
                          @Positive long departmentId) {}
}
