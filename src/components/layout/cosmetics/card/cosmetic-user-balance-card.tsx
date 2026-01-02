import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Coins, Trophy } from 'lucide-react';

export function CosmeticUserBalanceCard() {
  const { loggedInUser } = useContext(SecurityContext);

  if (!loggedInUser) {
    return (
      <div className="w-full max-w-4xl mx-auto">
        <div className="flex items-center justify-between p-6 rounded-xl border bg-card">
          <div className="flex items-center gap-4">
            <Skeleton className="h-12 w-12 rounded-full" />
            <div className="space-y-2">
              <Skeleton className="h-5 w-32" />
              <Skeleton className="h-4 w-48" />
            </div>
          </div>
          <Skeleton className="h-10 w-24" />
        </div>
      </div>
    );
  }

  return (
    <div className="w-full max-w-4xl mx-auto">
      <div className="relative overflow-hidden rounded-xl border bg-gradient-to-br from-card via-card to-primary/5">
        {/* Decorative elements */}
        <div className="absolute top-0 right-0 w-64 h-64 bg-primary/5 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2" />
        <div className="absolute bottom-0 left-0 w-48 h-48 bg-primary/5 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2" />

        <div className="relative p-6">
          <div className="flex items-center justify-between gap-6">
            {/* Left side - Balance display */}
            <div className="flex items-center gap-4">
              <div className="p-3 rounded-full bg-primary/10 ring-4 ring-primary/5">
                <Coins className="w-6 h-6 text-primary" />
              </div>

              <div>
                <p className="text-sm text-muted-foreground font-medium mb-1">
                  Your Balance
                </p>
                <div className="flex items-center gap-2">
                  <span className="text-3xl font-bold ">
                    {loggedInUser.tokenBalance.toLocaleString()}
                  </span>
                  <img src="/img/token.svg" alt="Token" className="w-7 h-7" />
                </div>
              </div>
            </div>

            <div className="hidden md:flex items-center gap-3 px-4 py-3 rounded-lg ">
              <div className="flex items-center gap-2">
                <Trophy className="w-6 h-6 text-yellow-500" />
              </div>
              <div className="text-sm">
                <p className="text-muted-foreground">
                  Earn tokens by completing
                </p>
                <p className="font-medium text-foreground">Game Achievements</p>
              </div>
            </div>
          </div>

          <div className="md:hidden mt-4 pt-4 border-t border-border/50">
            <div className="flex items-center gap-2 text-sm text-muted-foreground">
              <Trophy className="w-5 h-5 text-yellow-500" />
              <span>Earn tokens by completing Game Achievements</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
