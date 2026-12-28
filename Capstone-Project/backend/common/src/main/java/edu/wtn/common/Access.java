package edu.wtn.common;


import java.util.Locale;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

public final class Access {
    private Access() {}
    public static String email(String value) { return value.strip().toLowerCase(Locale.ROOT); }
    public static boolean has(Authentication auth,String role) {
        return auth.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_"+role));
    }
    public static void ownerOrAdmin(Authentication auth,String email) {
        if (!has(auth,"ADMIN") && !auth.getName().equals(email)) throw new AccessDeniedException("Access denied");
    }
}
