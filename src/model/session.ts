import type {SymbolType} from "./match.ts";


export interface Session {
    id: string;
    userId: string;
    username: string;
    symbol: SymbolType;
}
