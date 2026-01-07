import {
  type PropsWithChildren,
  useEffect,
  useState,
  useRef,
  useCallback,
  useMemo,
} from 'react';
import SecurityContext from './security-context';
import {
  addAccessTokenToAuthHeader,
  removeAccessTokenFromAuthHeader,
} from '@/services/auth';
import { isExpired } from 'react-jwt';
import Keycloak from 'keycloak-js';
import type { User } from '@/model/user.ts';
import { syncUserWithBackend } from '@/services/user/userService.ts';
import { useUser } from '@/hooks/use-user.ts';

declare global {
  interface Window {
    _env_?: {
      VITE_KC_URL?: string;
      VITE_KC_REALM?: string;
      VITE_KC_CLIENT_ID?: string;
      VITE_KIBANA_DASHBOARD_ID?: string;
      VITE_KIBANA_BASE_URL?: string;
    };
  }
}

const keycloakConfig = {
  url: window._env_?.VITE_KC_URL || import.meta.env.VITE_KC_URL,
  realm: window._env_?.VITE_KC_REALM || import.meta.env.VITE_KC_REALM,
  clientId:
    window._env_?.VITE_KC_CLIENT_ID || import.meta.env.VITE_KC_CLIENT_ID,
};

const keycloak: Keycloak = new Keycloak(keycloakConfig);

export default function SecurityContextProvider({
  children,
}: PropsWithChildren) {
  const [isInitialised, setIsInitialised] = useState(false);

  // Local state to trigger the query
  const [tokenUserId, setTokenUserId] = useState<string | undefined>(undefined);
  const [tokenRoles, setTokenRoles] = useState<string[]>([]);

  const listenersSet = useRef(false);

  // Fetch user from backend whenever tokenUserId is set
  const { data: backendUser } = useUser(tokenUserId);

  // Derive loggedInUser from backend data and token roles
  const loggedInUser = useMemo<User | undefined>(() => {
    if (backendUser && tokenUserId) {
      return {
        ...backendUser,
        roles: tokenRoles,
      };
    }
    return undefined;
  }, [backendUser, tokenUserId, tokenRoles]);

  const handleTokenUpdate = useCallback(async () => {
    if (!keycloak.idTokenParsed || !keycloak.tokenParsed) return;

    const id = keycloak.idTokenParsed.sub;
    const roles = keycloak.tokenParsed.realm_access?.roles ?? [];

    if (keycloak.token) {
      syncUserWithBackend().catch(console.error);
    }

    setTokenUserId(id);
    setTokenRoles(roles);
  }, []);

  const handleLogout = useCallback(() => {
    removeAccessTokenFromAuthHeader();
    setTokenUserId(undefined);
    setTokenRoles([]);
  }, []);

  useEffect(() => {
    let mounted = true;

    const initKeycloak = async () => {
      try {
        const authenticated = await keycloak.init({
          onLoad: 'check-sso',
          responseMode: 'fragment',
        });

        if (!mounted) return;

        if (authenticated) {
          addAccessTokenToAuthHeader(keycloak.token);
          await handleTokenUpdate();
        }
        setIsInitialised(true);
      } catch {
        if (!mounted) return;
        setIsInitialised(true);
      }
    };

    initKeycloak();

    if (!listenersSet.current) {
      listenersSet.current = true;

      keycloak.onAuthSuccess = () => {
        addAccessTokenToAuthHeader(keycloak.token);
        handleTokenUpdate();
      };

      keycloak.onAuthLogout = () => {
        handleLogout();
      };

      keycloak.onAuthError = () => {
        handleLogout();
      };

      keycloak.onTokenExpired = () => {
        keycloak.updateToken(-1).then(() => {
          addAccessTokenToAuthHeader(keycloak.token);
          handleTokenUpdate();
        });
      };
    }

    return () => {
      mounted = false;
    };
  }, [handleTokenUpdate, handleLogout]);

  const login = useCallback(() => {
    keycloak.login();
  }, []);

  const logout = useCallback(() => {
    keycloak.logout();
    handleLogout();
  }, [handleLogout]);

  const accountManagement = useCallback(() => {
    keycloak.accountManagement();
  }, []);

  const isAuthenticated = useCallback(() => {
    return !!keycloak.token && !isExpired(keycloak.token);
  }, []);

  const getAccessToken = useCallback((): string | undefined => {
    return keycloak.token;
  }, []);

  return (
    <SecurityContext.Provider
      value={{
        isInitialised,
        isAuthenticated,
        loggedInUser,
        login,
        logout,
        getAccessToken,
        changePassword: accountManagement,
      }}
    >
      {children}
    </SecurityContext.Provider>
  );
}
