import Keycloak, { type KeycloakConfig, type KeycloakInstance } from 'keycloak-js';

const keycloakConfig: KeycloakConfig = {
    url: 'http://localhost:8080',
    realm: 'boardgame-realm',
    clientId: 'boardgame-frontend'
};

let instance: KeycloakInstance | null = null;

export function getKeycloak(): KeycloakInstance {
    if (!instance) {
        instance = new Keycloak(keycloakConfig);
    }
    return instance;
}

export async function initKeycloak(options: { onLoad: 'check-sso' | 'login-required'; checkLoginIframe: boolean; pkceMethod: 'S256' } = { onLoad: 'check-sso', checkLoginIframe: false, pkceMethod: 'S256' }) {
    const kc = getKeycloak();
    const authenticated = await kc.init(options);
    (kc as KeycloakInstance & { didInitialize: boolean }).didInitialize = true;
    return authenticated;
}

export default getKeycloak;