import type {SymbolType} from "./match.ts";


export interface Player {
    userId?: string;
    username: string;
    symbol: SymbolType;
}
