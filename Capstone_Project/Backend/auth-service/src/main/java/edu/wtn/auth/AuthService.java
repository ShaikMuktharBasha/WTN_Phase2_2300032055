package edu.wtn.auth;


import edu.wtn.common.*;
import edu.wtn.common.Contracts.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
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
        if (linked!=null) {
            requireActiveStudent(linked);
            return session(linked);
        }

        var account=accounts.findById(Access.email(identity.email())).orElse(null);
        requireActiveStudent(account);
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

    private static void requireActiveStudent(Account account) {
        if (account==null || !account.active || account.role!=Account.Role.STUDENT) {
            throw new ResponseStatusException(FORBIDDEN,"Google sign-in requires an active student account with the same email");
        }
    }

    private Session session(Account account) {
        Instant now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer(BusinessConfiguration.ISSUER).subject(account.email)
            .issuedAt(now).expiresAt(now.plus(lifetime)).claim("role",account.role.name()).build();
        String token=jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return new Session(account.email,account.role.name(),token,lifetime.toSeconds());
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
