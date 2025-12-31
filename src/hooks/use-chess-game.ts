import { Chess, type Color, type Square } from 'chess.js';
import { useCallback, useEffect, useState } from 'react';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';

export interface LastMove {
  from: Square;
  to: Square;
}

export interface PendingPromotion {
  from: Square;
  to: Square;
  color: Color;
}

interface UseChessGameOptions {
  matchState: MatchState | null;
  onMove?: (move: Move) => void;
}

export function useChessGame({ matchState, onMove }: UseChessGameOptions) {
  const [game, setGame] = useState(new Chess());
  const [selectedSquare, setSelectedSquare] = useState<Square | null>(null);
  const [possibleMoves, setPossibleMoves] = useState<Square[]>([]);
  const [lastMove, setLastMove] = useState<LastMove | null>(null);
  const [pendingPromotion, setPendingPromotion] = useState<PendingPromotion | null>(null);

  const isMutable = matchState?.status === 'IN_PROGRESS';

  useEffect(() => {
    if (matchState?.fen) {
      const newGame = new Chess(matchState.fen);
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setGame(newGame);
      setSelectedSquare(null);
      setPossibleMoves([]);
      if (matchState.lastMove) {
        setLastMove({
          from: matchState.lastMove.from.toLocaleLowerCase() as Square,
          to: matchState.lastMove.to.toLocaleLowerCase() as Square,
        });
      }
    }
  }, [matchState?.fen, matchState?.lastMove]);

  const isPromotionMove = useCallback((from: Square, to: Square): boolean => {
    const piece = game.get(from);
    if (!piece || piece.type !== 'p') return false;
    
    const toRank = to[1];
    return (piece.color === 'w' && toRank === '8') || 
           (piece.color === 'b' && toRank === '1');
  }, [game]);

  const makeMove = useCallback((from: Square, to: Square, promotion?: string) => {
    if (!isMutable) return false;
    const newGame = new Chess(game.fen());

    try {
      const result = newGame.move({ from, to, promotion });

      if (result) {
        onMove?.({ from, to, promotion });
        setLastMove({ from, to });
        setGame(newGame);
        setSelectedSquare(null);
        setPossibleMoves([]);
        return true;
      }
    } catch (e) {
      console.log(e);
      return false;
    }
    return false;
  }, [game, onMove, isMutable]);

  const attemptMove = useCallback((from: Square, to: Square) => {
    if (!isMutable) return false;
    // Check if this is a promotion move
    if (isPromotionMove(from, to)) {
      const piece = game.get(from);
      setPendingPromotion({ from, to, color: piece!.color });
      return true;
    }
    return makeMove(from, to);
  }, [game, isPromotionMove, makeMove, isMutable]);

  const confirmPromotion = useCallback((piece: 'q' | 'r' | 'b' | 'n') => {
    if (!pendingPromotion) return;
    if (!isMutable) {
      setPendingPromotion(null);
      return;
    };
    makeMove(pendingPromotion.from, pendingPromotion.to, piece);
    setPendingPromotion(null);
  }, [pendingPromotion, makeMove, isMutable]);

  const cancelPromotion = useCallback(() => {
    setPendingPromotion(null);
    setSelectedSquare(null);
    setPossibleMoves([]);
  }, []);

  const handleSquareClick = useCallback((square: Square, playerColor: 'w' | 'b') => {
    if (!isMutable) return;
    
    // Don't allow moves while promotion dialog is open
    if (pendingPromotion) return;

    if (selectedSquare === square) {
      setSelectedSquare(null);
      setPossibleMoves([]);
      return;
    }

    if (selectedSquare) {
      const moveSuccess = attemptMove(selectedSquare, square);
      if (moveSuccess) return;
    }

    const piece = game.get(square);
    if (piece && piece.color === game.turn() && piece.color === playerColor) {
      setSelectedSquare(square);
      const moves = game.moves({ square, verbose: true });
      setPossibleMoves(moves.map(m => m.to));
    } else {
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  }, [game, selectedSquare, pendingPromotion, attemptMove, isMutable]);

  const handleDragStart = useCallback((square: Square) => {
    if (!isMutable) return;
    if (pendingPromotion) return;
    const moves = game.moves({ square, verbose: true });
    setPossibleMoves(moves.map(m => m.to));
    setSelectedSquare(square);
  }, [game, pendingPromotion, isMutable]);

  const handleDragEnd = useCallback((from: Square | null, to: Square | null) => {
    if (!isMutable) {
      setSelectedSquare(null);
      setPossibleMoves([]);
      return;
    }
    
    if (from && to && possibleMoves.includes(to)) {
      attemptMove(from, to);
    } else {
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  }, [possibleMoves, attemptMove, isMutable]);

  const canDrag = useCallback((square: Square, playerColor: 'w' | 'b') => {
    if (!isMutable) return false;
    if (pendingPromotion) return false;
    const piece = game.get(square);
    return piece !== null && piece!.color === game.turn() && piece!.color === playerColor;
  }, [game, pendingPromotion, isMutable]);

  return {
    game,
    selectedSquare,
    possibleMoves,
    lastMove,
    pendingPromotion,
    handleSquareClick,
    handleDragStart,
    handleDragEnd,
    canDrag,
    confirmPromotion,
    cancelPromotion,
  };
}