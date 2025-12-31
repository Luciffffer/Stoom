import type { Color } from "./color";
import type { Move } from "./move";

export interface Player {
  displayName: string;
  isAi: boolean;
  profilePictureUrl: string;
  secondsLeft: number;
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

export interface MatchState {
  matchId: string;
  fen: string;
  status: 'IN_PROGRESS' | 'FINISHED';
  whitePlayer: Player;
  blackPlayer: Player;
  yourColor: Color;
  lastMove: Move | null;
  deadlineForNextMove: Date | null;
  moveNumber: number;
  matchResult: MatchResult | null;
}