import { Button } from '@/components/ui/button.tsx';
import { useContext } from 'react';
import SecurityContext from '@/context/security/SecurityContext.ts';

export default function Hero() {
  const { isAuthenticated, login, isInitialised } = useContext(SecurityContext);
  return (
    <div className="flex-1 items-center justify-center pt-32 flex flex-col">
      <h1 className="text-6xl font-bold mb-9 text-center">
        Your Online Game Store
      </h1>
      <p className="text-muted-foreground max-w-sm text-center">
        Stoom{' '}
        <span className="px-2 py-0.5 rounded-sm text-sm bg-primary/15 text-[#8AEE5F] font-medium">
          /stom/
        </span>{' '}
        has been specially designed for you to play your favourite board games
        with your friends all in one place!
      </p>

      <div className="flex gap-4 items-center mt-12">
        <Button>All games</Button>

        {!isAuthenticated() && (
          <Button variant="outline" onClick={login} disabled={!isInitialised}>
            Sign up
          </Button>
        )}
      </div>
    </div>
  );
}
