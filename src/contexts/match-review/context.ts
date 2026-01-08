import type { Color } from '@/models/color';
import type { MatchState } from '@/models/match-state';
import type { MoveRecord } from '@/models/move-record';
import { createContext } from 'react';

export interface ReviewMatchContextValue {
  matchState: MatchState | null;
  color: Color | null;
  isLoading: boolean;
  currentMoveIndex: number;
  totalMoves: number;
  moveHistory: MoveRecord[];
  goToNextMove: () => void;
  goToPreviousMove: () => void;
  goToMove: (index: number) => void;
  goToStart: () => void;
  goToEnd: () => void;
  canGoNext: boolean;
  canGoPrevious: boolean;
  publishMove: () => void;
  publishResignation: () => void;
}

export const ReviewMatchContext = createContext<ReviewMatchContextValue | null>(null);