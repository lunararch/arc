package be.kdg.ip3.arc.testutil;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

public class TestJwtHelper {

    public static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor playerJwt(String keycloakId, String username) {
        return jwt()
                .authorities(new SimpleGrantedAuthority("ROLE_player"))
                .jwt(jwt -> jwt
                        .claim("sub", keycloakId)
                        .claim("preferred_username", username)
                        .claim("realm_access", Map.of("roles", List.of("player"))));
    }

    public static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor adminJwt(String keycloakId, String username) {
        return jwt()
                .authorities(
                        new SimpleGrantedAuthority("ROLE_admin"),
                        new SimpleGrantedAuthority("ROLE_player"))
                .jwt(jwt -> jwt
                        .claim("sub", keycloakId)
                        .claim("preferred_username", username)
                        .claim("realm_access", Map.of("roles", List.of("admin", "player"))));
    }

    public static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor playerJwtWithEmail(
            String keycloakId, String username, String email) {
        return jwt()
                .authorities(new SimpleGrantedAuthority("ROLE_player"))
                .jwt(jwt -> jwt
                        .claim("sub", keycloakId)
                        .claim("preferred_username", username)
                        .claim("email", email)
                        .claim("realm_access", Map.of("roles", List.of("player"))));
    }

    public static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor playerJwtWithFullProfile(
            String keycloakId, String username, String email, String firstName, String lastName) {
        return jwt()
                .authorities(new SimpleGrantedAuthority("ROLE_player"))
                .jwt(jwt -> jwt
                        .claim("sub", keycloakId)
                        .claim("preferred_username", username)
                        .claim("email", email)
                        .claim("given_name", firstName)
                        .claim("family_name", lastName)
                        .claim("realm_access", Map.of("roles", List.of("player"))));
    }
}
