import { createContext, useContext, useEffect, useState } from 'react';
import { getKeycloak, initKeycloak } from '../keycloak';
import { type KeycloakInstance, type KeycloakProfile } from 'keycloak-js';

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
                        checkLoginIframe: false,
                        pkceMethod: 'S256'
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
                        console.log('Loaded user profile from token:', profile);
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
                            checkLoginIframe: false,
                            pkceMethod: 'S256'
                        });
                        if (!isMounted) return;
                        setAuthenticated(Boolean(auth));
                        setInitialized(true);
                    }
                    
                    return;
                }
                
                const kcAny = keycloak as KeycloakInstance & { didInitialize?: boolean };
                
                if (kcAny?.didInitialize) {
                    if (!isMounted) return;
                    console.log('Already initialized, authenticated:', kcAny.authenticated);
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
                    checkLoginIframe: false,
                    pkceMethod: 'S256'
                });

                if (!isMounted) return;

                console.log('Keycloak init result in AuthContext', { auth, authenticated: keycloak.authenticated, token: keycloak.token });
                
                setAuthenticated(Boolean(auth));
                
                if (auth) {
                    const profile = await keycloak.loadUserProfile();
                    console.log('Loaded user profile:', profile);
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

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
};