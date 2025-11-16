package be.kdg.ip3.arc.config;

import be.kdg.ip3.arc.domain.SecurityContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class JwtUtils {
    public SecurityContext extractSecurityContext(Jwt jwt) {
        return SecurityContext.builder()
                .userId(jwt.getSubject())
                .username(jwt.getClaimAsString("preferred_username"))
                .email(jwt.getClaimAsString("email"))
                .firstName(jwt.getClaimAsString("given_name"))
                .lastName(jwt.getClaimAsString("family_name"))
                .roles(extractRoles(jwt))
                .tokenId(jwt.getId())
                .expirationTime(jwt.getExpiresAt() != null ? jwt.getExpiresAt().getEpochSecond() : 0)
                .issuedAt(jwt.getIssuedAt() != null ? jwt.getIssuedAt().getEpochSecond() : 0)
                .build();
    }

    public SecurityContext extractSecurityContext(Authentication authentication) {
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return extractSecurityContext(jwt);
        }
        throw new IllegalArgumentException("Invalid authentication principal type");
    }

    private Set<String> extractRoles(Jwt jwt) {
        Set<String> roles = new HashSet<>();

        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            List<String> realmRoles = (List<String>) realmAccess.get("roles");
            if (realmRoles != null) {
                roles.addAll(realmRoles);
            }
        }

        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            // Add client-specific roles if needed
        }

        return roles;
    }
}
