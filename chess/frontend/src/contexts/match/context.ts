import type { MatchState } from '@/models/match-state';
import type { Move } from '@/models/move';
import { createContext } from 'react';

export interface MatchContextValue {
  matchState: MatchState | null;
  color: 'WHITE' | 'BLACK' | null;
  publishMove: (move: Move) => void;
  publishResignation: () => void;
}

export const MatchContext = createContext<MatchContextValue | null>(null);
