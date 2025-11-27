export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';


export interface Lobby {
    id: string;
    gameId: string;
    type: LobbyType;
}

export interface CreateLobbyPayload {
    gameId: string;
    type: LobbyType;
}