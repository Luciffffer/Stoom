import type { Square } from 'chess.js';

export const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'] as const;

export function getSquareNotation(rowIndex: number, colIndex: number): Square {
  const actualRank = 8 - rowIndex;
  const actualFile = FILES[colIndex];
  return `${actualFile}${actualRank}` as Square;
}

export function getDisplayPosition(
  rowIndex: number,
  colIndex: number,
  isWhite: boolean
): { displayRow: number; displayCol: number } {
  return {
    displayRow: isWhite ? rowIndex : 7 - rowIndex,
    displayCol: isWhite ? colIndex : 7 - colIndex,
  };
}

export function squareToCoords(square: Square): { file: number; rank: number } {
  const file = square.charCodeAt(0) - 'a'.charCodeAt(0);
  const rank = parseInt(square[1]) - 1;
  return { file, rank };
}

// Piece image retrieval

const PIECE_TYPES = ['p', 'r', 'n', 'b', 'q', 'k'] as const;
const COLORS = ['w', 'b'] as const;

export function preloadChessPieces(): Promise<void[]> {
  const promises = COLORS.flatMap(color =>
    PIECE_TYPES.map(type => {
      return new Promise<void>((resolve, reject) => {
        const img = new Image();
        img.onload = () => resolve();
        img.onerror = reject;
        img.src = `/play/blitz-chess/maestro/${color}${type}.svg`;
      });
    })
  );
  
  return Promise.all(promises);
}

export function getPieceImage(piece: { color: string; type: string }): string {
  const color = piece.color;
  const type = piece.type === 'n' ? 'n' : piece.type.toLowerCase();
  return `/play/blitz-chess/maestro/${color}${type}.svg`;
}

export function getPieceTypeFromServerResponse(type: string): string {
  switch (type.toLowerCase()) {
    case 'pawn':
      return 'p';
    case 'rook':
      return 'r';
    case 'knight':
      return 'n';
    case 'bishop':
      return 'b';
    case 'queen':
      return 'q';
    case 'king':
      return 'k';
    default:
      return '';
  }
}