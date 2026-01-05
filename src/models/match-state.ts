import type { Color } from "./color";

export interface Player {
  displayName: string;
  isAi: boolean;
  profilePictureUrl: string;
  secondsLeft: number;
  elo: number;
  startingElo: number;
  eloDelta: number;
}

export interface MatchResult {
  winner: Color | null;
  reason: 'CHECKMATE'
    | 'RESIGNATION'
    | 'TIMEOUT'
    | 'ABANDONMENT'
    | 'STALEMATE'
    | 'INSUFFICIENT_MATERIAL'
    | 'THREEFOLD_REPETITION'
    | 'FIFTY_MOVE_RULE'
    | 'SERVER_ERROR';
  draw: boolean;
}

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

export interface MatchState {
  matchId: string;
  fen: string;
  status: 'IN_PROGRESS' | 'FINISHED';
  whitePlayer: Player;
  blackPlayer: Player;
  yourColor: Color;
  lastMove: MoveRecord | null;
  deadlineForNextMove: Date | null;
  moveNumber: number;
  matchResult: MatchResult | null;
}