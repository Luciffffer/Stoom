import type { Color } from "./color";
import type { MoveRecord } from "./move-record";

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

export interface MatchState {
  matchId: string;
  fen: string;
  status: 'IN_PROGRESS' | 'FINISHED';
  whitePlayer: Player;
  blackPlayer: Player;
  lastMove: MoveRecord | null;
  deadlineForNextMove: Date | null;
  moveNumber: number;
  matchResult: MatchResult | null;
}