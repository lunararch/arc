package be.kdg.ip3.arc.auth.domain;

import lombok.Getter;

import java.util.Set;

@Getter
public class SecurityContext {
    private String userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Set<String> roles;
    private String tokenId;
    private long expirationTime;
    private long issuedAt;

    public SecurityContext() {
    }

    public SecurityContext(String userId, String username, String email,
                           String firstName, String lastName, Set<String> roles,
                           String tokenId, long expirationTime, long issuedAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles = roles;
        this.tokenId = tokenId;
        this.expirationTime = expirationTime;
        this.issuedAt = issuedAt;
    }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean isAdmin() {
        return hasRole("admin");
    }

    public boolean isPlayer() {
        return hasRole("player");
    }

    public boolean isExpired() {
        return System.currentTimeMillis() / 1000 > expirationTime;
    }

    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return username;
    }
}
