import Keycloak, { type KeycloakConfig, type KeycloakInstance, type KeycloakInitOptions } from 'keycloak-js';

const keycloakConfig: KeycloakConfig = {
    url: '/auth',
    realm: 'boardgame-realm',
    clientId: 'boardgame-frontend'
};

let instance: KeycloakInstance | null = null;

const defaultInitOptions: KeycloakInitOptions = {
    onLoad: 'check-sso',
    checkLoginIframe: false,
    pkceMethod: 'S256'
};

export function getKeycloak(): KeycloakInstance {
    if (!instance) {
        instance = new Keycloak(keycloakConfig);
    }
    return instance;
}

export async function initKeycloak(options: KeycloakInitOptions = {}) {
    const kc = getKeycloak();
    const silentCheckOptions = typeof window !== 'undefined'
        ? { silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html` }
        : {};

    const initOptions: KeycloakInitOptions = {
        ...defaultInitOptions,
        ...silentCheckOptions,
        ...options
    };

    const authenticated = await kc.init(initOptions);
    (kc as KeycloakInstance & { didInitialize: boolean }).didInitialize = true;
    return authenticated;
}

export default getKeycloak;