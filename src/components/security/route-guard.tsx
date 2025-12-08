import { type PropsWithChildren, useContext, useEffect } from 'react';
import SecurityContext from '@/context/security/security-context.ts';

export function RouteGuard({ children }: PropsWithChildren) {
  const { isInitialised, isAuthenticated, login } = useContext(SecurityContext);

  useEffect(() => {
    if (isInitialised && !isAuthenticated()) {
      login();
    }
  }, [isAuthenticated, isInitialised, login]);

  if (!isAuthenticated()) {
    return <div className="text-center">Authenticating</div>;
  }

  return children;
}
