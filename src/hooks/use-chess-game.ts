import { Chess, type Square } from 'chess.js';
import { useEffect, useState } from 'react';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';

export interface LastMove {
  from: Square;
  to: Square;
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

  useEffect(() => {
    if (matchState?.fen) {
      const newGame = new Chess(matchState.fen);
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setGame(newGame);
      setSelectedSquare(null);
      setPossibleMoves([]);
      // Set lastMove from matchState if available
      if (matchState.lastMove) {
        setLastMove({
          from: matchState.lastMove.from as Square,
          to: matchState.lastMove.to as Square,
        });
      }
    }
  }, [matchState?.fen, matchState?.lastMove]);

  const makeMove = (from: Square, to: Square, promotion?: string) => {
    const newGame = new Chess(game.fen());

    try {
      const result = newGame.move({ from, to, promotion });

      if (result) {
        if (onMove) {
          onMove({ from, to, promotion });
        }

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
  };

  const handleSquareClick = (square: Square, playerColor: 'w' | 'b') => {
    if (selectedSquare === square) {
      setSelectedSquare(null);
      setPossibleMoves([]);
      return;
    }

    if (selectedSquare) {
      const moveSuccess = makeMove(selectedSquare, square);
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
  };

  const handleDragStart = (square: Square) => {
    const moves = game.moves({ square, verbose: true });
    setPossibleMoves(moves.map(m => m.to));
    setSelectedSquare(square);
  };

  const handleDragEnd = (from: Square | null, to: Square | null) => {
    if (from && to && possibleMoves.includes(to)) {
      makeMove(from, to);
    } else {
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  };

  const canDrag = (square: Square, playerColor: 'w' | 'b') => {
    const piece = game.get(square);
    return piece !== null && piece?.color === game.turn() && piece.color === playerColor;
  };

  return {
    game,
    selectedSquare,
    possibleMoves,
    lastMove,
    handleSquareClick,
    handleDragStart,
    handleDragEnd,
    canDrag,
  };
}