export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';
export type LobbyStatus = 'PREGAME' | 'INGAME' | 'ENDED';


export interface Lobby {
    id: string;
    gameId: string;
    type: LobbyType;
    status: LobbyStatus;
}

export interface CreateLobbyPayload {
    gameId: string;
    type: LobbyType;
}