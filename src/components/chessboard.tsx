import { type Color } from 'chess.js';
import type { Move } from '../models/move';
import type { MatchState } from '../models/match-state';
import { useBoardSize } from '../hooks/use-board-size';
import { useChessGame } from '../hooks/use-chess-game';
import ChessSquare from './chess-square';
import {
  FILES,
  getDisplayPosition,
  getSquareNotation,
} from '../lib/chess-utils';

interface ChessboardProps {
  matchState: MatchState | null;
  color: 'WHITE' | 'BLACK' | null;
  onMove?: (move: Move) => void;
}

function Chessboard({ matchState, color, onMove }: ChessboardProps) {
  const { boardSize, containerRef } = useBoardSize();
  const { game, selectedSquare, possibleMoves, handleSquareClick } =
    useChessGame({
      matchState,
      onMove,
    });

  const playerColor: Color = color === 'BLACK' ? 'b' : 'w';
  const board = game.board();

  return (
    <div
      className="flex-1 flex items-center justify-center w-full"
      ref={containerRef}
    >
      <div
        className="grid grid-cols-8 grid-rows-8"
        style={{ width: boardSize, height: boardSize }}
      >
        {board.map((row, rowIndex) =>
          row.map((piece, colIndex) => {
            const squareNotation = getSquareNotation(rowIndex, colIndex);
            const { displayRow, displayCol } = getDisplayPosition(
              rowIndex,
              colIndex,
              playerColor === 'w'
            );

            const isDark = (rowIndex + colIndex) % 2 === 1;
            const isSelected = selectedSquare === squareNotation;
            const isPossibleMove = possibleMoves.includes(squareNotation);

            return (
              <ChessSquare
                key={squareNotation}
                piece={piece}
                isDark={isDark}
                isSelected={isSelected}
                isPossibleMove={isPossibleMove}
                displayRow={displayRow}
                displayCol={displayCol}
                actualRank={8 - rowIndex}
                actualFile={FILES[colIndex]}
                onClick={() => handleSquareClick(squareNotation, playerColor)}
              />
            );
          })
        )}
      </div>
    </div>
  );
}

export default Chessboard;
