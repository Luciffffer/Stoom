import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';

export function CosmeticUserBalanceCard() {
  const { loggedInUser } = useContext(SecurityContext);

  if (!loggedInUser) {
    return <Skeleton className="h-5 w-32 bg-muted rounded" />;
  }
  return (
    <div
      style={{ background: 'var(--cosmetic-card-bg)' }}
      className="flex gap-2 p-4  rounded-md place-self-center"
    >
      <span className="text-xl"> {loggedInUser.tokenBalance}</span>
      <img src="/img/token.svg" alt="Token" className="w-6 h-6 ml-1" />
    </div>
  );
}
