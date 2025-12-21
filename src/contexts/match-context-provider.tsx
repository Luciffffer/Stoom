import { usePlay } from '@/hooks/use-play';
import { MatchContext } from './match-context';

interface MatchProviderProps {
  ticket: string;
  children: React.ReactNode;
}

export function MatchProvider({ ticket, children }: MatchProviderProps) {
  const matchData = usePlay({ ticket });

  return (
    <MatchContext.Provider value={matchData}>{children}</MatchContext.Provider>
  );
}
