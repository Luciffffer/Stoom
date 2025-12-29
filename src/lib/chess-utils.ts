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

export function getPieceImage(piece: { color: string; type: string }): string {
  const color = piece.color;
  const type = piece.type === 'n' ? 'n' : piece.type.toLowerCase();
  return `/play/blitz-chess/maestro/${color}${type}.svg`;
}

export function squareToCoords(square: Square): { file: number; rank: number } {
  const file = square.charCodeAt(0) - 'a'.charCodeAt(0);
  const rank = parseInt(square[1]) - 1;
  return { file, rank };
}