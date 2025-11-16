/* eslint-disable react-refresh/only-export-components */
import React, { createContext, useContext, useEffect, useState } from 'react';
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

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [authenticated, setAuthenticated] = useState(false);
    const [user, setUser] = useState<KeycloakProfile | null>(null);
    const [initialized, setInitialized] = useState(false);
    const [kc] = useState(() => getKeycloak());

    useEffect(() => {
        let isMounted = true;
        let intervalId: number | undefined;

        const ensureInit = async () => {
            try {
                const kcAny = kc as KeycloakInstance & { didInitialize?: boolean };
                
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

                console.log('Keycloak init result in AuthContext', { auth, authenticated: kc.authenticated, token: kc.token });
                
                setAuthenticated(Boolean(auth));
                
                if (auth) {
                    const profile = await kc.loadUserProfile();
                    console.log('Loaded user profile:', profile);
                    if (isMounted) setUser(profile);
                }

                setInitialized(true);

                intervalId = window.setInterval(() => {
                    kc.updateToken(70).catch(() => {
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
    // Only log in development
    if (import.meta.env.DEV) {
        console.log('useAuth context:', { 
            authenticated: context?.authenticated, 
            hasUser: !!context?.user,
            hasToken: !!context?.token 
        });
    }
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
};