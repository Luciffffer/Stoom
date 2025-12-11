import { Chess, type Square } from 'chess.js';
import { useEffect, useState } from 'react';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';

interface UseChessGameOptions {
  matchState: MatchState | null;
  onMove?: (move: Move) => void;
}

export function useChessGame({ matchState, onMove }: UseChessGameOptions) {
  const [game, setGame] = useState(new Chess());
  const [selectedSquare, setSelectedSquare] = useState<Square | null>(null);
  const [possibleMoves, setPossibleMoves] = useState<Square[]>([]);

  // Update game when matchState changes
  useEffect(() => {
    if (matchState?.fen) {
      const newGame = new Chess(matchState.fen);
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setGame(newGame);
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  }, [matchState?.fen]);

  const makeMove = (move: { from: Square; to: Square; promotion?: string }) => {
    const newGame = new Chess(game.fen());

    try {
      const result = newGame.move(move);

      if (result) {
        if (onMove) {
          onMove({
            from: move.from,
            to: move.to,
            promotion: move.promotion,
          });
        }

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
      const moveSuccess = makeMove({
        from: selectedSquare,
        to: square,
        promotion: undefined,
      });

      if (moveSuccess) return;
    }

    const piece = game.get(square);
    if (
      piece &&
      piece.color === game.turn() &&
      piece.color === playerColor
    ) {
      setSelectedSquare(square);

      const moves = game.moves({ square, verbose: true });
      const destinations = moves.map(m => m.to);
      setPossibleMoves(destinations);
    } else {
      setSelectedSquare(null);
      setPossibleMoves([]);
    }
  };

  return {
    game,
    selectedSquare,
    possibleMoves,
    handleSquareClick,
  };
}