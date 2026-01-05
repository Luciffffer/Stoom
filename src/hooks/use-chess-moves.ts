import { Chess, type Color, type Square } from 'chess.js';
import { useCallback, useState } from 'react';
import type { Move } from '../models/move';

export interface PendingPromotion {
  from: Square;
  to: Square;
  color: Color;
}

interface UseChessMovesOptions {
  game: Chess;
  isGameActive: boolean;
  playerColor: Color;
  onMove?: (move: Move) => void;
  applyOptimisticMove: (from: Square, to: Square, promotion?: string) => boolean;
}

export function useChessMoves({ 
  game, 
  isGameActive, 
  playerColor,
  onMove,
  applyOptimisticMove 
}: UseChessMovesOptions) {
  const [pendingPromotion, setPendingPromotion] = useState<PendingPromotion | null>(null);

  const isPlayerTurn = game.turn() === playerColor;
  const canMove = isGameActive && isPlayerTurn;

  const isPromotionMove = useCallback((from: Square, to: Square): boolean => {
    const piece = game.get(from);
    if (!piece || piece.type !== 'p') return false;
    
    const toRank = to[1];
    return (piece.color === 'w' && toRank === '8') || 
           (piece.color === 'b' && toRank === '1');
  }, [game]);

  const executeMove = useCallback((from: Square, to: Square, promotion?: string): boolean => {
    if (!canMove) return false;

    // Apply optimistic update
    const success = applyOptimisticMove(from, to, promotion);
    if (success) {
      // Notify server
      onMove?.({ from, to, promotion });
    }
    return success;
  }, [canMove, onMove, applyOptimisticMove]);

  const attemptMove = useCallback((from: Square, to: Square): boolean => {
    if (!canMove) return false;

    if (isPromotionMove(from, to)) {
      const piece = game.get(from);
      if (piece) {
        setPendingPromotion({ from, to, color: piece.color });
        return true;
      }
    }

    return executeMove(from, to);
  }, [canMove, isPromotionMove, executeMove, game]);

  const confirmPromotion = useCallback((piece: 'q' | 'r' | 'b' | 'n') => {
    if (!pendingPromotion) return;
    executeMove(pendingPromotion.from, pendingPromotion.to, piece);
    setPendingPromotion(null);
  }, [pendingPromotion, executeMove]);

  const cancelPromotion = useCallback(() => {
    setPendingPromotion(null);
  }, []);

  return {
    canMove,
    isPlayerTurn,
    pendingPromotion,
    attemptMove,
    confirmPromotion,
    cancelPromotion,
  };
}