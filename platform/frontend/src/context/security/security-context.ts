import { createContext } from 'react';
import type { User } from '@/model/user.ts';

export type SecurityContext = {
  isInitialised: boolean;
  isAuthenticated: () => boolean;
  loggedInUser: User | undefined;
  login: () => void;
  logout: () => void;
  getAccessToken: () => string | undefined;
  changePassword: () => void; //
};

export default createContext<SecurityContext>({
  isInitialised: false,
  isAuthenticated: () => false,
  loggedInUser: undefined,
  login: () => {},
  logout: () => {},
  getAccessToken: () => undefined,
  changePassword: () => {},
});
