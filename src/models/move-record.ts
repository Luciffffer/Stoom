import type { Color } from "chess.js";

export interface MoveRecord {
  from: string;
  to: string;
  pieceMoved: string;
  promotionPieceType?: string;
  colorMoved: Color;
  previousFen: string;
  capturedPieceType?: string;
  isEnPassant: boolean;
  isCastling: boolean;
  moveNumber: number;
  fenSnapshot: string;
  isCheck: boolean;
  isCheckmate: boolean;
}