import { type Color } from 'chess.js';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';
import { useChessGameState } from './use-chess-game-state';
import { useChessMoves } from './use-chess-moves';
import { useChessInteraction } from './use-chess-interaction';

interface UseChessGameOptions {
  matchState: MatchState | null;
  playerColor: Color;
  onMove?: (move: Move) => void;
}

export function useChessGame({ matchState, playerColor, onMove }: UseChessGameOptions) {
  const { game, lastMove, isGameActive, applyOptimisticMove } = useChessGameState({ matchState });

  const { 
    canMove,
    isPlayerTurn,
    pendingPromotion, 
    attemptMove, 
    confirmPromotion, 
    cancelPromotion 
  } = useChessMoves({ 
    game, 
    isGameActive, 
    playerColor,
    onMove,
    applyOptimisticMove
  });

  const interaction = useChessInteraction({
    game,
    playerColor,
    canMove,
    hasPendingPromotion: pendingPromotion !== null,
    attemptMove,
  });

  return {
    game,
    lastMove: lastMove,
    pendingPromotion,
    isPlayerTurn,
    confirmPromotion,
    cancelPromotion,
    ...interaction,
  };
}

export type { LastMove } from './use-chess-game-state';
export type { PendingPromotion } from './use-chess-moves';