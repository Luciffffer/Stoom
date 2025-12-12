import type { Piece } from 'chess.js';
import { getPieceImage } from '../lib/chess-utils';

interface ChessSquareProps {
  piece: Piece | null;
  isDark: boolean;
  isSelected: boolean;
  isPossibleMove: boolean;
  displayRow: number;
  displayCol: number;
  actualRank: number;
  actualFile: string;
  onClick: () => void;
}

function ChessSquare({
  piece,
  isDark,
  isSelected,
  isPossibleMove,
  displayRow,
  displayCol,
  actualRank,
  actualFile,
  onClick,
}: ChessSquareProps) {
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
            className="z-10 pointer-events-none h-[80%] w-[80%]"
            alt={`${piece.color}${piece.type}`}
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
