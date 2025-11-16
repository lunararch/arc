package be.kdg.ip3.arc.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KeycloakConfiguration {
    private String realm;
    private String clientId;
    private String serverUrl;
    private String jwkSetUri;
    private String issuerUri;

    public String getTokenEndpoint() {
        return String.format("%s/realms/%s/protocol/openid-connect/token", serverUrl, realm);
    }

    public String getAuthorizationEndpoint() {
        return String.format("%s/realms/%s/protocol/openid-connect/auth", serverUrl, realm);
    }

    public String getLogoutEndpoint() {
        return String.format("%s/realms/%s/protocol/openid-connect/logout", serverUrl, realm);
    }
}
