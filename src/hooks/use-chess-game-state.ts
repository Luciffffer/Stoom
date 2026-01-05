import { Chess, type Square } from 'chess.js';
import { useEffect, useRef, useState } from 'react';
import type { MatchState } from '../models/match-state';

export interface LastMove {
  from: Square;
  to: Square;
  isPending?: boolean;
}

interface UseChessGameStateOptions {
  matchState: MatchState | null;
}

export function useChessGameState({ matchState }: UseChessGameStateOptions) {
  const [game, setGame] = useState(() => new Chess());
  const [lastMove, setLastMove] = useState<LastMove | null>(null);
  const lastConfirmedFenRef = useRef<string | null>(null);

  const isGameActive = matchState?.status === 'IN_PROGRESS';

  useEffect(() => {
    if (!matchState?.fen) return;

    lastConfirmedFenRef.current = matchState.fen;
    const newGame = new Chess(matchState.fen);
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setGame(newGame);

    if (matchState.lastMove) {
      setLastMove({
        from: matchState.lastMove.from.toLowerCase() as Square,
        to: matchState.lastMove.to.toLowerCase() as Square,
        isPending: false
      });
    } else {
      setLastMove(null);
    }
  }, [matchState?.fen, matchState?.lastMove]);

  const applyOptimisticMove = (from: Square, to: Square, promotion?: string) => {
    const newGame = new Chess(game.fen());
    try {
      const result = newGame.move({ from, to, promotion });
      if (result) {
        setGame(newGame);
        setLastMove({ from, to, isPending: true });
        return true;
      }
    } catch (error) {
      console.error('Failed to apply optimistic move:', error);
      return false;
    }
    return false;
  };

  return {
    game,
    setGame,
    lastMove,
    isGameActive,
    applyOptimisticMove,
  };
}