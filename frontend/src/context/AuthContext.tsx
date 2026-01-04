import {createContext, useContext, useEffect, useState} from 'react';
import {getKeycloak, initKeycloak} from '../keycloak';
import {type KeycloakInstance, type KeycloakProfile} from 'keycloak-js';

const STRIPE_AUTH_STORAGE_KEY = 'stripe_redirect_auth';
const STRIPE_AUTH_MAX_AGE = 5 * 60 * 1000;

interface AuthContextType {
    keycloak: KeycloakInstance;
    authenticated: boolean;
    user: KeycloakProfile | null;
    token: string | undefined;
    login: () => void;
    logout: () => void;
    hasRole: (role: string) => boolean;
    isAdmin: () => boolean;
    isPlayer: () => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
    const [authenticated, setAuthenticated] = useState(false);
    const [user, setUser] = useState<KeycloakProfile | null>(null);
    const [initialized, setInitialized] = useState(false);
    const kc = getKeycloak();

    useEffect(() => {
        let isMounted = true;
        let intervalId: number | undefined;

        const ensureInit = async () => {
            const keycloak = getKeycloak();
            try {
                const urlParams = new URLSearchParams(window.location.search);
                const urlToken = urlParams.get('token');

                if (urlToken) {
                    console.log('Token found in URL, establishing session with Keycloak');
                    urlParams.delete('token');
                    const remainingParams = urlParams.toString();
                    const newUrl = remainingParams
                        ? `${window.location.pathname}?${remainingParams}`
                        : window.location.pathname;
                    window.history.replaceState({}, document.title, newUrl);

                    await initKeycloak({
                        onLoad: 'check-sso',
                        checkLoginIframe: false
                    });

                    try {
                        const tokenPayload = JSON.parse(atob(urlToken.split('.')[1]));

                        const kcInternal = keycloak as KeycloakInstance & {
                            token?: string;
                            authenticated?: boolean;
                            tokenParsed?: Record<string, unknown>;
                            subject?: string;
                            realmAccess?: { roles: string[] };
                            resourceAccess?: Record<string, unknown>;
                        };

                        kcInternal.token = urlToken;
                        kcInternal.authenticated = true;
                        kcInternal.tokenParsed = tokenPayload;
                        kcInternal.subject = tokenPayload.sub || '';
                        kcInternal.realmAccess = tokenPayload.realm_access || { roles: [] };
                        kcInternal.resourceAccess = tokenPayload.resource_access || {};

                        if (!isMounted) return;

                        setAuthenticated(true);

                        const profile = await keycloak.loadUserProfile();
                        if (isMounted) setUser(profile);

                        setInitialized(true);

                        intervalId = window.setInterval(() => {
                            keycloak.updateToken(70).catch(() => {
                                console.error('Failed to refresh token');
                            });
                        }, 60000);
                    } catch (error) {
                        console.error('Error setting up token session:', error);
                        const auth = await initKeycloak({
                            onLoad: 'login-required',
                            checkLoginIframe: false
                        });
                        if (!isMounted) return;
                        setAuthenticated(Boolean(auth));
                        setInitialized(true);
                    }

                    return;
                }

                const urlParams2 = new URLSearchParams(window.location.search);
                const isStripeReturn = urlParams2.get('success') === 'true' || urlParams2.get('canceled') === 'true';
                const savedAuthStr = sessionStorage.getItem(STRIPE_AUTH_STORAGE_KEY);
                
                if (isStripeReturn && savedAuthStr) {
                    try {
                        const savedAuth = JSON.parse(savedAuthStr);
                        const authAge = Date.now() - savedAuth.timestamp;
                        
                        if (authAge < STRIPE_AUTH_MAX_AGE && savedAuth.token && savedAuth.refreshToken) {

                            await initKeycloak({
                                onLoad: 'check-sso',
                                checkLoginIframe: false
                            });
                            
                            const kcInternal = keycloak as KeycloakInstance & {
                                token?: string;
                                refreshToken?: string;
                                idToken?: string;
                                authenticated?: boolean;
                                tokenParsed?: Record<string, unknown>;
                                subject?: string;
                                realmAccess?: { roles: string[] };
                                resourceAccess?: Record<string, unknown>;
                            };
                            
                            kcInternal.refreshToken = savedAuth.refreshToken;
                            
                            try {
                                await keycloak.updateToken(-1);
                                
                                if (keycloak.authenticated && keycloak.token) {
                                    sessionStorage.removeItem(STRIPE_AUTH_STORAGE_KEY);
                                    
                                    if (!isMounted) return;
                                    setAuthenticated(true);
                                    
                                    const profile = await keycloak.loadUserProfile();
                                    if (isMounted) setUser(profile);
                                    setInitialized(true);
                                    
                                    intervalId = window.setInterval(() => {
                                        keycloak.updateToken(70).catch(() => {
                                            console.error('Failed to refresh token');
                                        });
                                    }, 60000);
                                    
                                    return;
                                }
                            } catch {

                                const tokenPayload = JSON.parse(atob(savedAuth.token.split('.')[1]));
                                const tokenExp = tokenPayload.exp * 1000;
                                
                                if (tokenExp > Date.now()) {
                                    kcInternal.token = savedAuth.token;
                                    kcInternal.refreshToken = savedAuth.refreshToken;
                                    kcInternal.idToken = savedAuth.idToken;
                                    kcInternal.authenticated = true;
                                    kcInternal.tokenParsed = tokenPayload;
                                    kcInternal.subject = tokenPayload.sub || '';
                                    kcInternal.realmAccess = tokenPayload.realm_access || { roles: [] };
                                    kcInternal.resourceAccess = tokenPayload.resource_access || {};
                                    
                                    sessionStorage.removeItem(STRIPE_AUTH_STORAGE_KEY);
                                    
                                    if (!isMounted) return;
                                    setAuthenticated(true);
                                    
                                    try {
                                        const profile = await keycloak.loadUserProfile();
                                        if (isMounted) setUser(profile);
                                    } catch {
                                        console.warn('[AuthContext] Could not load profile, but session restored');
                                    }
                                    
                                    setInitialized(true);
                                    
                                    intervalId = window.setInterval(() => {
                                        keycloak.updateToken(70).catch(() => {
                                            console.error('Failed to refresh token');
                                        });
                                    }, 60000);
                                    
                                    return;
                                }
                            }
                        }
                        
                        sessionStorage.removeItem(STRIPE_AUTH_STORAGE_KEY);
                    } catch (parseError) {
                        console.error('[AuthContext] Error parsing saved auth state:', parseError);
                        sessionStorage.removeItem(STRIPE_AUTH_STORAGE_KEY);
                    }
                }

                const kcAny = keycloak as KeycloakInstance & { didInitialize?: boolean };

                if (kcAny?.didInitialize) {
                    if (!isMounted) return;
                    setAuthenticated(Boolean(kcAny.authenticated));
                    if (kcAny.authenticated) {
                        const profile = await kcAny.loadUserProfile();
                        if (isMounted) setUser(profile);
                    }
                    setInitialized(true);
                    return;
                }

                const auth = await initKeycloak({
                    onLoad: 'check-sso',
                    checkLoginIframe: false
                });

                if (!isMounted) return;

                setAuthenticated(Boolean(auth));

                if (auth) {
                    const profile = await keycloak.loadUserProfile();
                    if (isMounted) setUser(profile);
                }

                setInitialized(true);

                intervalId = window.setInterval(() => {
                    keycloak.updateToken(70).catch(() => {
                        console.error('Failed to refresh token');
                    });
                }, 60000);
            } catch (error) {
                if (!isMounted) return;
                console.error('Keycloak initialization failed', error);
                setInitialized(true);
            }
        };

        ensureInit();

        return () => {
            isMounted = false;
            if (intervalId) {
                clearInterval(intervalId);
            }
        };
    }, []);

    const login = () => {
        if (!initialized) {
            console.error('Keycloak not initialized yet');
            return;
        }
        if (!kc || !kc.login) {
            console.error('Keycloak instance is not available');
            return;
        }

        kc.login({ redirectUri: window.location.origin }).catch((error) => {
            console.error('Error calling keycloak.login', error);
        });
    };

    const logout = () => {
        if (!initialized) {
            console.error('Keycloak not initialized yet');
            return;
        }
        if (!kc || !kc.logout) {
            console.error('Keycloak.logout is not available');
            return;
        }

        kc.logout({ redirectUri: window.location.origin }).catch((error) => {
            console.error('Error calling keycloak.logout', error);
        });
    };

    const hasRole = (role: string): boolean => {
        if (!kc || !kc.hasRealmRole) return false;
        return kc.hasRealmRole(role);
    };

    const isAdmin = (): boolean => {
        return hasRole('admin');
    };

    const isPlayer = (): boolean => {
        return hasRole('player');
    };

    if (!initialized) {
        return <div>Loading...</div>;
    }

    return (
        <AuthContext.Provider value={{
            keycloak: kc,
            authenticated,
            user,
            token: kc.token,
            login,
            logout,
            hasRole,
            isAdmin,
            isPlayer
        }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
};