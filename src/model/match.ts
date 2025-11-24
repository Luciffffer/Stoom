import type {Board} from "./board.ts";

export type MatchType = "AI" | "PVP";

export interface Match {
    id: string;
    board: Board;
    matchType: MatchType;
}
