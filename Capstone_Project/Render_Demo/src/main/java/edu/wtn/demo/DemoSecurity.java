package edu.wtn.demo;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;
import static edu.wtn.common.BusinessConfiguration.*;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
class DemoSecurity {
    @Bean
    SecretKeySpec signingKey(@Value("${portal.jwt.secret}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
        if (bytes.length < 32) throw new IllegalArgumentException("JWT_SECRET must decode to at least 32 bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKeySpec key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKeySpec key) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

    @Bean
    SecurityFilterChain demoSecurityChain(HttpSecurity http, @Value("${portal.frontend.origin}") String origin)
        throws Exception {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(origin));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "Authorization", BROWSER_HEADER));
        cors.setAllowCredentials(true);
        var corsSource = new UrlBasedCorsConfigurationSource();
        corsSource.registerCorsConfiguration("/**", cors);

        var authorities = new JwtAuthenticationConverter();
        authorities.setJwtGrantedAuthoritiesConverter(jwt -> switch (jwt.getClaimAsString("role")) {
            case "ADMIN" -> List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
            case "FACULTY" -> List.of(new SimpleGrantedAuthority("ROLE_FACULTY"));
            case "STUDENT" -> List.of(new SimpleGrantedAuthority("ROLE_STUDENT"));
            case "ONBOARDING" -> List.of(new SimpleGrantedAuthority("ROLE_ONBOARDING"));
            default -> List.of();
        });
        var bearer = new DefaultBearerTokenResolver();
        return http.cors(conf -> conf.configurationSource(corsSource))
            .csrf(conf -> conf.disable())
            .logout(conf -> conf.disable())
            .sessionManagement(conf -> conf.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(conf -> conf
                .requestMatchers("/internal/**").denyAll()
                .requestMatchers(HttpMethod.GET, "/actuator/health", "/departments/catalogue").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register","/auth/register/staff", "/auth/logout", "/auth/google", "/auth/google/challenge").permitAll()
                .requestMatchers(HttpMethod.POST,"/auth/google/profile").hasRole("ONBOARDING")
                .requestMatchers(HttpMethod.GET,"/auth/me").hasAnyRole("ADMIN","FACULTY","STUDENT","ONBOARDING")
                .anyRequest().hasAnyRole("ADMIN","FACULTY","STUDENT"))
            .oauth2ResourceServer(conf -> conf
                .bearerTokenResolver(request -> {
                    String path = request.getServletPath();
                    if (List.of("/auth/login", "/auth/logout", "/auth/register","/auth/register/staff", "/auth/google", "/auth/google/challenge", "/actuator/health",
                        "/departments/catalogue").contains(path)) return null;
                    String token = bearer.resolve(request);
                    if (token != null) return token;
                    var cookies = request.getCookies();
                    if (cookies != null) for (var cookie : cookies) {
                        if (SESSION_COOKIE.equals(cookie.getName())) return cookie.getValue();
                    }
                    return null;
                })
                .jwt(jwt -> jwt.jwtAuthenticationConverter(authorities))
                .authenticationEntryPoint((req,res,error) -> reject(res,401,"Authentication required")))
            .exceptionHandling(conf -> conf
                .authenticationEntryPoint((req,res,error) -> reject(res,401,"Authentication required"))
                .accessDeniedHandler((req,res,error) -> reject(res,403,"Access denied")))
            .addFilterBefore(new OncePerRequestFilter() {
                @Override
                protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                    if (!List.of("GET","HEAD","OPTIONS").contains(request.getMethod()) &&
                        !"same-origin".equals(request.getHeader(BROWSER_HEADER))) {
                        reject(response,403,"Missing same-origin request header");
                        return;
                    }
                    chain.doFilter(request,response);
                }
            }, LogoutFilter.class)
            .build();
    }

    private static void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":"+status+",\"message\":\""+message+"\"}");
    }
}
