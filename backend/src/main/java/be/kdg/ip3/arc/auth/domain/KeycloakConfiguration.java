package be.kdg.ip3.arc.auth.domain;

import lombok.Getter;

@Getter
public class KeycloakConfiguration {
    private String realm;
    private String clientId;
    private String serverUrl;
    private String jwkSetUri;
    private String issuerUri;

    public KeycloakConfiguration() {
    }

    public KeycloakConfiguration(String realm, String clientId, String serverUrl,
                                 String jwkSetUri, String issuerUri) {
        this.realm = realm;
        this.clientId = clientId;
        this.serverUrl = serverUrl;
        this.jwkSetUri = jwkSetUri;
        this.issuerUri = issuerUri;
    }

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
