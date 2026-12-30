package edu.wtn.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
class GoogleIdentity {
    private static final Set<String> GOOGLE_ISSUERS=Set.of("https://accounts.google.com","accounts.google.com");
    private final String clientId;
    private final JwtDecoder decoder;

    GoogleIdentity(@Value("${GOOGLE_OAUTH_CLIENT_ID:}") String clientId) {
        this.clientId=clientId.trim();
        if (!enabled()) {
            decoder=null;
            return;
        }
        var googleDecoder=NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        googleDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(),token -> {
            var audience=token.getAudience();
            String authorizedParty=token.getClaimAsString("azp");
            boolean validAudience=audience!=null && audience.contains(this.clientId)
                && (authorizedParty==null ? audience.size()==1 : this.clientId.equals(authorizedParty));
            String issuer=token.getClaimAsString("iss");
            if (issuer!=null && GOOGLE_ISSUERS.contains(issuer) && validAudience && token.getExpiresAt()!=null) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        }));
        decoder=googleDecoder;
    }

    boolean enabled() { return !clientId.isEmpty(); }
    String clientId() { return clientId; }

    Claims verify(String credential,String expectedNonce) {
        if (!enabled()) throw new ResponseStatusException(NOT_FOUND,"Google sign-in is unavailable");
        if (expectedNonce==null) throw invalid();
        Jwt token;
        try { token=decoder.decode(credential); }
        catch (JwtException e) { throw invalid(); }

        String nonce=token.getClaimAsString("nonce");
        String email=token.getClaimAsString("email");
        String subject=token.getSubject();
        if (nonce==null || !MessageDigest.isEqual(nonce.getBytes(StandardCharsets.UTF_8),expectedNonce.getBytes(StandardCharsets.UTF_8))
            || !Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified"))
            || email==null || email.isBlank() || email.length()>254
            || subject==null || subject.isBlank() || subject.length()>255) {
            throw invalid();
        }
        String hostedDomain=token.getClaimAsString("hd");
        boolean authoritative=edu.wtn.common.Access.email(email).endsWith("@gmail.com")
            || (hostedDomain!=null && !hostedDomain.isBlank());
        return new Claims(subject,email,authoritative);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(UNAUTHORIZED,"Google identity could not be verified. Start Google sign-in again");
    }

    record Claims(String subject,String email,boolean authoritativeEmail) {}
}
