import { type PropsWithChildren, useEffect, useState } from 'react';
import SecurityContext from './security-context';
import {
  addAccessTokenToAuthHeader,
  removeAccessTokenFromAuthHeader,
} from '@/services/auth';
import { isExpired } from 'react-jwt';
import Keycloak from 'keycloak-js';
import type { User } from '@/model/user.ts';
import { syncUserWithBackend } from '@/services/userService.ts';

declare global {
  interface Window {
    _env_?: {
      VITE_KC_URL?: string;
      VITE_KC_REALM?: string;
      VITE_KC_CLIENT_ID?: string;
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
  const [loggedInUser, setLoggedInUser] = useState<User | undefined>(undefined);
  const [isInitialised, setIsInitialised] = useState(false);

  useEffect(() => {
    keycloak.init({ onLoad: 'check-sso' });
  }, []);

  keycloak.onReady = () => {
    setIsInitialised(true);
  };

  keycloak.onAuthSuccess = () => {
    addAccessTokenToAuthHeader(keycloak.token);
    updateUserFromToken();
  };

  keycloak.onAuthLogout = () => {
    removeAccessTokenFromAuthHeader();
  };

  keycloak.onAuthError = () => {
    removeAccessTokenFromAuthHeader();
  };

  keycloak.onTokenExpired = () => {
    keycloak.updateToken(-1).then(function () {
      addAccessTokenToAuthHeader(keycloak.token);
      updateUserFromToken();
    });
  };

  function login() {
    keycloak.login();
  }

  function logout() {
    keycloak.logout();
    removeAccessTokenFromAuthHeader();
    setLoggedInUser(undefined);
  }

  function isAuthenticated() {
    if (keycloak.token) return !isExpired(keycloak.token);
    else return false;
  }

  function updateUserFromToken() {
    if (!keycloak.idTokenParsed || !keycloak.tokenParsed) return;

    const id = keycloak.idTokenParsed.sub ?? '';
    const username = keycloak.idTokenParsed.preferred_username ?? '';
    const firstName = keycloak.idTokenParsed.given_name ?? '';
    const lastName = keycloak.idTokenParsed.family_name ?? '';
    const email = keycloak.idTokenParsed.email ?? '';
    const realmRoles = keycloak.tokenParsed.realm_access?.roles ?? [];

    setLoggedInUser({
      id,
      username,
      firstName,
      lastName,
      email,
      roles: realmRoles,
    });

    if (keycloak.token) {
      syncUserWithBackend();
    }
  }

  return (
    <SecurityContext.Provider
      value={{
        isInitialised,
        isAuthenticated,
        loggedInUser,
        login,
        logout,
      }}
    >
      {children}
    </SecurityContext.Provider>
  );
}
