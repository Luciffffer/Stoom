import { type PropsWithChildren, useContext, useEffect } from 'react';
import SecurityContext from '@/context/security/security-context.ts';

export function RouteGuard({ children }: PropsWithChildren) {
  const { isInitialised, isAuthenticated, login } = useContext(SecurityContext);

  const fullUrl = window.location.href;
  const hasOAuthParams =
    fullUrl.includes('code=') ||
    fullUrl.includes('session_state=') ||
    fullUrl.includes('state=') ||
    fullUrl.includes('iss=');

  useEffect(() => {
    if (isInitialised && !isAuthenticated() && !hasOAuthParams) {
      login();
    }
  }, [isAuthenticated, isInitialised, login, hasOAuthParams]);

  if (!isInitialised) {
    return <div className="text-center">Authenticating</div>;
  }

  if (hasOAuthParams && !isAuthenticated()) {
    return <div className="text-center">Authenticating</div>;
  }

  if (!isAuthenticated()) {
    return <div className="text-center">Authenticating</div>;
  }

  return children;
}
