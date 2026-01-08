import type { Color } from "./color";
import type { MatchResult, Player } from "./match-state";
import type { MoveRecord } from "./move-record";

export interface MatchReviewResponse {
  matchId: string;
  matchResult: MatchResult;
  whitePlayer: Player;
  blackPlayer: Player;
  yourColor: Color;
  moveHistory: MoveRecord[];
}