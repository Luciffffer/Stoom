import { createContext } from 'react';
import type { Square, Color } from 'chess.js';
import type { LastMove } from '@/hooks/use-chess-game';

interface ChessboardContextValue {
  playerColor: Color;
  selectedSquare: Square | null;
  possibleMoves: Square[];
  lastMove: LastMove | null;
  squareSize: number;
  handleSquareClick: (square: Square) => void;
  canDrag: (square: Square) => boolean;
  isPossibleMove: (square: Square) => boolean;
  isLastMoveSquare: (square: Square) => boolean;
}

export const ChessboardContext = createContext<ChessboardContextValue | null>(null);