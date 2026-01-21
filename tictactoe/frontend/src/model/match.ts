import type {Board} from "./board.ts";

export type MatchType = "AI" | "PVP";

export type SymbolType = "X" | "O";

export interface Match {
    id: string;
    board: Board;
    matchType: MatchType;

    aiSymbol?: SymbolType;
    opponentUserId: string;
    opponentUsername: string;
    opponentSymbol: SymbolType;

    currentPlayerUserId: string; // userId
    turnStartedAt: string; // ISO date string
    turnEndsAt: string; // ISO date string

    winner: string; // userId, empty if ai won
    isDraw: boolean;
    isOver: boolean;

}
