import { Chess, type Color, type Square } from 'chess.js';
import { useCallback, useState } from 'react';

interface UseChessInteractionOptions {
  game: Chess;
  playerColor: Color;
  canMove: boolean;
  hasPendingPromotion: boolean;
  attemptMove: (from: Square, to: Square) => boolean;
}

export function useChessInteraction({ 
  game, 
  playerColor, 
  canMove,
  hasPendingPromotion,
  attemptMove 
}: UseChessInteractionOptions) {
  const [selectedSquare, setSelectedSquare] = useState<Square | null>(null);
  const [possibleMoves, setPossibleMoves] = useState<Square[]>([]);

  const clearSelection = useCallback(() => {
    setSelectedSquare(null);
    setPossibleMoves([]);
  }, []);

  const selectSquare = useCallback((square: Square) => {
    const piece = game.get(square);
    if (piece && piece.color === game.turn() && piece.color === playerColor) {
      setSelectedSquare(square);
      const moves = game.moves({ square, verbose: true });
      setPossibleMoves(moves.map(m => m.to));
      return true;
    }
    return false;
  }, [game, playerColor]);

  const handleSquareClick = useCallback((square: Square) => {
    if (!canMove || hasPendingPromotion) return;

    // Deselect if clicking the same square
    if (selectedSquare === square) {
      clearSelection();
      return;
    }

    // Try to move if a square is already selected
    if (selectedSquare) {
      const moveSuccess = attemptMove(selectedSquare, square);
      if (moveSuccess) {
        clearSelection();
        return;
      }
    }

    // Select the clicked square if it has a movable piece
    if (!selectSquare(square)) {
      clearSelection();
    }
  }, [canMove, hasPendingPromotion, selectedSquare, attemptMove, selectSquare, clearSelection]);

  const handleDragStart = useCallback((square: Square) => {
    if (!canMove || hasPendingPromotion) return;
    selectSquare(square);
  }, [canMove, hasPendingPromotion, selectSquare]);

  const handleDragEnd = useCallback((from: Square | null, to: Square | null) => {
    if (!canMove) {
      clearSelection();
      return;
    }
    
    if (from && to && possibleMoves.includes(to)) {
      attemptMove(from, to);
    }
    
    clearSelection();
  }, [canMove, possibleMoves, attemptMove, clearSelection]);

  const canDrag = useCallback((square: Square) => {
    if (!canMove || hasPendingPromotion) return false;
    const piece = game.get(square);
    return piece !== null && piece?.color === game.turn() && piece?.color === playerColor;
  }, [game, playerColor, canMove, hasPendingPromotion]);

  return {
    selectedSquare,
    possibleMoves,
    handleSquareClick,
    handleDragStart,
    handleDragEnd,
    canDrag,
  };
}