package edu.wtn.common;


import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
@EnableScheduling
@EnableKafka
@Import({ApiErrors.class, Outbox.class})
public class BusinessConfiguration {
    public static final String ISSUER = "wtn-student-portal";
    public static final String SESSION_COOKIE = "wtn_session";
    public static final String INTERNAL_HEADER = "X-Portal-Service-Key";
    public static final String BROWSER_HEADER = "X-Portal-Request";

    @Bean
    SecretKeySpec signingKey(@Value("${portal.jwt.secret}") String secret) {
        byte[] key = java.util.Base64.getDecoder().decode(secret);
        if (key.length < 32) throw new IllegalArgumentException("JWT_SECRET must decode to at least 32 bytes");
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKeySpec key) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKeySpec key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    feign.RequestInterceptor internalFeign(@Value("${portal.internal.secret}") String secret) {
        return request -> request.header(INTERNAL_HEADER, secret);
    }

    @Bean
    DefaultErrorHandler kafkaErrors(org.springframework.kafka.core.KafkaTemplate<String,String> kafka) {
        var recoverer = new org.springframework.kafka.listener.DeadLetterPublishingRecoverer(
            kafka, (record,error) -> new org.apache.kafka.common.TopicPartition(record.topic()+".DLT", record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        recoverer.setWaitForSendResultTimeout(Duration.ofSeconds(8));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 4L));
    }

    @Bean
    SecurityFilterChain secure(HttpSecurity http, @Value("${portal.internal.secret}") String internal,
        @Value("${spring.application.name}") String service) throws Exception {
        if (internal.length() < 32) throw new IllegalArgumentException("INTERNAL_SECRET requires at least 32 characters");
        var roles = new JwtAuthenticationConverter();
        roles.setJwtGrantedAuthoritiesConverter(token -> {
            String role = token.getClaimAsString("role");
            return role!=null && List.of("ADMIN","FACULTY","STUDENT","ONBOARDING").contains(role)
                ? List.of(new SimpleGrantedAuthority("ROLE_"+role)) : List.of();
        });
        var bearer = new DefaultBearerTokenResolver();
        http.csrf(csrf -> csrf.disable()).logout(logout -> logout.disable())
            .sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,e) -> reject(response,401,"Authentication required"))
                .accessDeniedHandler((request,response,e) -> reject(response,403,"Access denied")))
            .authorizeHttpRequests(access -> {
                access.requestMatchers(HttpMethod.OPTIONS,"/**").permitAll()
                    .requestMatchers("/actuator/health","/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html").permitAll()
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/internal/**").hasRole("INTERNAL");
                if ("auth-service".equals(service)) {
                    access.requestMatchers(HttpMethod.POST,"/auth/login","/auth/register","/auth/register/staff","/auth/logout","/auth/google","/auth/google/challenge").permitAll()
                        .requestMatchers(HttpMethod.POST,"/auth/google/profile").hasRole("ONBOARDING")
                        .requestMatchers(HttpMethod.GET,"/auth/me").hasAnyRole("ADMIN","FACULTY","STUDENT","ONBOARDING");
                }
                if ("course-service".equals(service)) access.requestMatchers(HttpMethod.GET,"/departments/catalogue").permitAll();
                access.anyRequest().hasAnyRole("ADMIN","FACULTY","STUDENT");
            })
            .oauth2ResourceServer(oauth -> oauth.bearerTokenResolver(request -> {
                if (path(request).startsWith("/internal/")) return null;
                if (List.of("/auth/login","/auth/register","/auth/register/staff","/auth/logout","/auth/google","/auth/google/challenge","/departments/catalogue").contains(path(request))) return null;
                String header = bearer.resolve(request);
                if (header != null) return header;
                var cookies = request.getCookies();
                if (cookies != null) for (var cookie : cookies) {
                    if (SESSION_COOKIE.equals(cookie.getName())) return cookie.getValue();
                }
                return null;
            }).authenticationEntryPoint((request,response,e) -> reject(response,401,"Invalid or expired session"))
              .jwt(jwt -> jwt.jwtAuthenticationConverter(roles)))
            .addFilterBefore(new OncePerRequestFilter() {
                @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
                    throws IOException,ServletException {
                    if (path(req).startsWith("/internal/")) {
                        String supplied = req.getHeader(INTERNAL_HEADER);
                        if (supplied != null && MessageDigest.isEqual(internal.getBytes(StandardCharsets.UTF_8),
                            supplied.getBytes(StandardCharsets.UTF_8))) {
                            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                                "internal", null, List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))));
                        }
                    }
                    chain.doFilter(req,res);
                }
            },AnonymousAuthenticationFilter.class)
            .addFilterBefore(new OncePerRequestFilter() {
                @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
                    throws IOException,ServletException {
                    boolean unsafe = !List.of("GET","HEAD","OPTIONS").contains(req.getMethod());
                    boolean cookieOnly = req.getHeader("Authorization") == null && req.getCookies() != null;
                    boolean authAction = List.of("/auth/login","/auth/register","/auth/register/staff","/auth/logout","/auth/google","/auth/google/challenge").contains(path(req));
                    if (unsafe && !path(req).startsWith("/internal/") && (cookieOnly || authAction)
                        && !"same-origin".equals(req.getHeader(BROWSER_HEADER))) {
                        reject(res,403,"Missing same-origin request header");
                        return;
                    }
                    chain.doFilter(req,res);
                }
            },LogoutFilter.class);
        return http.build();
    }

    private static String path(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private static void reject(HttpServletResponse response,int status,String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":"+status+",\"message\":\""+message+"\"}");
    }
}
