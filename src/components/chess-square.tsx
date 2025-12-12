import type { Piece } from 'chess.js';
import { getPieceImage } from '../lib/chess-utils';

interface ChessSquareProps {
  piece: Piece | null;
  isDark: boolean;
  isSelected: boolean;
  isPossibleMove: boolean;
  isDragging: boolean;
  displayRow: number;
  displayCol: number;
  actualRank: number;
  actualFile: string;
  onClick: () => void;
  onDragStart: () => void;
  onDragEnd: () => void;
  onDrop: () => void;
}

function ChessSquare({
  piece,
  isDark,
  isSelected,
  isPossibleMove,
  isDragging,
  displayRow,
  displayCol,
  actualRank,
  actualFile,
  onClick,
  onDragStart,
  onDragEnd,
  onDrop,
}: ChessSquareProps) {
  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault(); // Required to allow dropping
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    onDrop();
  };

  return (
    <div
      className={`w-full h-full flex items-center justify-center aspect-square relative
        text-gray-500
        ${isDark ? 'bg-[#559A48]' : 'bg-[#DAEAD7]'}`}
      style={{
        gridRow: displayRow + 1,
        gridColumn: displayCol + 1,
      }}
      onClick={onClick}
      onDragOver={handleDragOver}
      onDrop={handleDrop}
    >
      {isSelected && (
        <div
          className="absolute top-0 left-0 w-full h-full bg-yellow-300/40 
            pointer-events-none"
        />
      )}

      {isPossibleMove && !piece && (
        <div
          className="absolute top-0 left-0 w-full h-full 
            flex items-center justify-center pointer-events-none"
        >
          <div className="w-1/4 h-1/4 rounded-full bg-black/20" />
        </div>
      )}

      {piece && (
        <>
          {isPossibleMove && (
            <div
              className="absolute top-0 left-0 w-full h-full 
                flex items-center justify-center pointer-events-none"
            >
              <div className="w-2/3 h-2/3 rounded-full ring-4 ring-black/20" />
            </div>
          )}
          <img
            src={getPieceImage(piece)}
            className={`z-10 h-[80%] w-[80%] cursor-grab active:cursor-grabbing
              ${isDragging ? 'opacity-50' : 'opacity-100'}`}
            alt={`${piece.color}${piece.type}`}
            draggable
            onDragStart={onDragStart}
            onDragEnd={onDragEnd}
          />
        </>
      )}

      {/* Coordinates */}
      {displayCol === 0 && (
        <span
          className="absolute top-1/2 h-fit -translate-y-1/2 -left-6 pointer-events-none
            font-medium font-heading"
        >
          {actualRank}
        </span>
      )}
      {displayRow === 7 && (
        <span
          className="absolute left-1/2 h-fit -translate-x-1/2 -bottom-9 pointer-events-none
            font-medium font-heading"
        >
          {actualFile}
        </span>
      )}
    </div>
  );
}

export default ChessSquare;
