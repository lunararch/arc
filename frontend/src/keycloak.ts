import Keycloak, { type KeycloakConfig, type KeycloakInstance, type KeycloakInitOptions } from 'keycloak-js';

const keycloakConfig: KeycloakConfig = {
    url: '/auth',
    realm: 'boardgame-realm',
    clientId: 'boardgame-frontend'
};

let instance: KeycloakInstance | null = null;

// Detect Web Crypto API availability for PKCE
// PKCE with S256 requires crypto.subtle which is only available in secure contexts
// (HTTPS or localhost). For production, serve over HTTPS.
const supportsWebCrypto = typeof window !== 'undefined' &&
    (window.isSecureContext || window.location?.protocol === 'https:') &&
    !!(window.crypto && (window.crypto as any).subtle);

const defaultInitOptions: KeycloakInitOptions = {
    onLoad: 'check-sso',
    silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
    checkLoginIframe: false,
    // Only use PKCE if Web Crypto is available
    ...(supportsWebCrypto ? { pkceMethod: 'S256' } : {})
};

if (!supportsWebCrypto) {
    console.warn('[Keycloak] Web Crypto API not available - PKCE S256 disabled. Serve app over HTTPS to enable PKCE for better security.');
}

export function getKeycloak(): KeycloakInstance {
    if (!instance) {
        instance = new Keycloak(keycloakConfig);
    }
    return instance;
}

export async function initKeycloak(options: KeycloakInitOptions = {}) {
    const kc = getKeycloak();
    // Don't use silent SSO iframe when checkLoginIframe is false
    // This prevents "Timeout when waiting for 3rd party check iframe message" errors

    const initOptions: KeycloakInitOptions = {
        ...defaultInitOptions,
        ...options
    };

    const authenticated = await kc.init(initOptions);
    (kc as KeycloakInstance & { didInitialize: boolean }).didInitialize = true;
    return authenticated;
}

export default getKeycloak;