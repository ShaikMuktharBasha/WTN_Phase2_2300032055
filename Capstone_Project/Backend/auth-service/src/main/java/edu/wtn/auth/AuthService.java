package edu.wtn.auth;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class AuthService {
    private final AccountRepository accounts;
    private final StudentClient students;
    private final JwtEncoder jwt;
    private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder(12);
    private final String dummyHash=passwords.encode("unavailable-account");
    private final Duration lifetime;
    private final AccountInsert insertAccount;

    public AuthService(AccountRepository accounts,StudentClient students,JwtEncoder jwt,AccountInsert insertAccount,
        @Value("${portal.jwt.lifetime:PT30M}") Duration lifetime) {
        this.accounts=accounts;this.students=students;this.jwt=jwt;this.lifetime=lifetime;this.insertAccount=insertAccount;
    }

    public void register(Registration profile,String password) {
        var account=ensure(profile.email(),password,Account.Role.STUDENT,false);
        if (account.active) throw new ResponseStatusException(CONFLICT,"An account already uses this email");
        students.register(profile);
        account.active=true;
        accounts.save(account);
    }

    public void provisionFaculty(AccountProvision input) {
        ensure(input.email(),input.password(),Account.Role.FACULTY,true);
    }

    private Account ensure(String input,String password,Account.Role role,boolean active) {
        String email=Access.email(input);
        validatePassword(password);
        var existing=accounts.findById(email);
        if (existing.isEmpty()) {
            var account=new Account();
            account.email=email;account.role=role;account.passwordHash=passwords.encode(password);account.active=active;
            try {
                // Persist is required here. Merge could overwrite a concurrently created account.
                return insertAccount.insert(account);
            } catch (DataIntegrityViolationException e) {
                existing=accounts.findById(email);
                if (existing.isEmpty()) throw e;
            }
        }
        var account=existing.orElseThrow();
        if (account.role!=role || !passwords.matches(password,account.passwordHash)) {
            throw new ResponseStatusException(CONFLICT,"An account already uses this email");
        }
        return account;
    }

    private static void validatePassword(String password) {
        if (password.length()<10 || password.getBytes(StandardCharsets.UTF_8).length>72) {
            throw new ResponseStatusException(BAD_REQUEST,"Use at least 10 characters and at most 72 UTF-8 bytes for the password");
        }
    }

    public Session login(String input,String password) {
        var account=accounts.findById(Access.email(input)).orElse(null);
        if (password.getBytes(StandardCharsets.UTF_8).length>72 ||
            !passwords.matches(password,account==null?dummyHash:account.passwordHash) || account==null || !account.active) {
            throw new ResponseStatusException(UNAUTHORIZED,"Invalid email or password");
        }
        return session(account);
    }

    Session loginWithGoogle(GoogleIdentity.Claims identity,String password) {
        var linked=accounts.findByGoogleSubject(identity.subject()).orElse(null);
        if (linked!=null) return session(linked);

        String email=Access.email(identity.email());
        var account=accounts.findById(email).orElse(null);
        if (account==null) return createGoogleStudent(identity,email);
        if (account.role!=Account.Role.STUDENT || !account.active) {
            throw new ResponseStatusException(FORBIDDEN,"This account cannot use Google sign-in. Use your portal password");
        }
        if (account.googleSubject!=null) throw new ResponseStatusException(CONFLICT,"A different Google account is already linked");
        if (password==null) return null;
        if (password.getBytes(StandardCharsets.UTF_8).length>72 || !passwords.matches(password,account.passwordHash)) {
            throw new ResponseStatusException(UNAUTHORIZED,"Incorrect portal password");
        }
        if (accounts.linkGoogle(account.email,identity.subject())!=1) {
            throw new ResponseStatusException(CONFLICT,"The account link changed. Start Google sign-in again");
        }
        return session(account);
    }

    private Session createGoogleStudent(GoogleIdentity.Claims identity,String email) {
        if (!identity.authoritativeEmail()) {
            throw new ResponseStatusException(FORBIDDEN,
                "Use a Gmail or Google Workspace account to register with Google, or create a password account first");
        }
        var student=new Account();
        student.email=email;
        student.role=Account.Role.STUDENT;
        student.googleSubject=identity.subject();
        // Satisfy the existing non-null password column with an unshared, random credential.
        student.passwordHash=passwords.encode(UUID.randomUUID().toString());
        try {
            return session(insertAccount.insert(student));
        } catch (DataIntegrityViolationException e) {
            return accounts.findByGoogleSubject(identity.subject()).map(this::session).orElseThrow(() ->
                new ResponseStatusException(CONFLICT,"The account changed. Start Google sign-in again"));
        }
    }

    Session completeGoogleProfile(String email,Registration profile) {
        var account=accounts.findById(email).filter(found->found.role==Account.Role.STUDENT && found.googleSubject!=null)
            .orElseThrow(()->new ResponseStatusException(FORBIDDEN,"Google student sign-in is required"));
        if (!email.equals(Access.email(profile.email()))) {
            throw new ResponseStatusException(FORBIDDEN,"Use the email address from your Google sign-in");
        }
        if (!account.active) {
            students.register(profile);
            account.active=true;
            accounts.save(account);
        }
        return session(account);
    }

    private Session session(Account account) {
        Instant now=Instant.now();
        String role=account.active?account.role.name():"ONBOARDING";
        var claims=JwtClaimsSet.builder().issuer(BusinessConfiguration.ISSUER).subject(account.email)
            .issuedAt(now).expiresAt(now.plus(lifetime)).claim("role",role).build();
        String token=jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return new Session(account.email,role,token,lifetime.toSeconds());
    }

    @Bean
    CommandLineRunner bootstrapAccounts(@Value("${DEMO_ADMIN_EMAIL:}") String admin,
        @Value("${DEMO_FACULTY_EMAIL:}") String faculty,@Value("${DEMO_STUDENT_EMAIL:}") String student,
        @Value("${DEMO_PASSWORD:}") String password) {
        return args -> {
            seed(admin,password,Account.Role.ADMIN);
            seed(faculty,password,Account.Role.FACULTY);
            seed(student,password,Account.Role.STUDENT);
        };
    }

    private void seed(String email,String password,Account.Role role) {
        if (!email.isBlank() && accounts.findById(Access.email(email)).isEmpty()) ensure(email,password,role,true);
    }

    public record Session(String email,String role,String token,long expiresIn) {}
}
