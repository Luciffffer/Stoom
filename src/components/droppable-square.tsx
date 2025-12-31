import { useDroppable } from '@dnd-kit/core';
import type { Square } from 'chess.js';
import { memo } from 'react';
import { useChessboard } from '@/contexts/chessboard';

interface DroppableSquareProps {
  square: Square;
  isDark: boolean;
  displayRow: number;
  displayCol: number;
  actualRank: number;
  actualFile: string;
  hasPiece: boolean;
  children?: React.ReactNode;
}

const DroppableSquare = memo(function DroppableSquare({
  square,
  isDark,
  displayRow,
  displayCol,
  actualRank,
  actualFile,
  hasPiece,
  children,
}: DroppableSquareProps) {
  const {
    selectedSquare,
    isPossibleMove,
    isLastMoveSquare,
    handleSquareClick,
  } = useChessboard();

  const { setNodeRef, isOver } = useDroppable({
    id: square,
    data: { square },
  });

  const isSelected = selectedSquare === square;
  const isPossible = isPossibleMove(square);
  const isLastMove = isLastMoveSquare(square);
  const showHoverHighlight = isOver && isPossible;

  return (
    <div
      ref={setNodeRef}
      className={`w-full h-full flex items-center justify-center aspect-square relative
        text-gray-500 transition-[filter] duration-150
        ${isDark ? 'bg-[#559A48]' : 'bg-[#DAEAD7]'}
        ${showHoverHighlight ? 'brightness-110' : ''}`}
      style={{
        gridRow: displayRow + 1,
        gridColumn: displayCol + 1,
      }}
      onClick={() => handleSquareClick(square)}
    >
      {/* Selection highlight */}
      {isSelected && (
        <div className="absolute inset-0 bg-yellow-400/50 pointer-events-none" />
      )}

      {/* Move indicator - empty square */}
      {isPossible && !hasPiece && (
        <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div
            className={`w-[30%] h-[30%] rounded-full bg-black/20 transition-transform duration-150
              ${showHoverHighlight ? 'scale-125' : 'scale-100'}`}
          />
        </div>
      )}

      {/* Move indicator - capture */}
      {isPossible && hasPiece && (
        <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div
            className={`w-[85%] h-[85%] rounded-full ring-[6px] ring-black/20 transition-transform duration-150
              ${showHoverHighlight ? 'scale-105' : 'scale-100'}`}
          />
        </div>
      )}

      {/* Piece */}
      {children}

      {/* Last move highlight */}
      {isLastMove && !isSelected && (
        <div
          className={`absolute inset-0 pointer-events-none
          ${isDark ? 'bg-yellow-500/40' : 'bg-yellow-400/40'}`}
        />
      )}

      {/* Coordinates */}
      {displayCol === 0 && (
        <span
          className={`absolute top-0.5 left-0.5 text-xs font-semibold pointer-events-none select-none
            ${isDark ? 'text-[#eeeed2]' : 'text-[#769656]'}`}
        >
          {actualRank}
        </span>
      )}
      {displayRow === 7 && (
        <span
          className={`absolute bottom-0.5 right-1 text-xs font-semibold pointer-events-none select-none
            ${isDark ? 'text-[#eeeed2]' : 'text-[#769656]'}`}
        >
          {actualFile}
        </span>
      )}
    </div>
  );
});

export default DroppableSquare;
